package dev.sha256.shaCore.config;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.function.Function;
import java.util.logging.Logger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ConfigDefaultsTest {

    private static final String JAR_FILE = """
            # The chat prefix
            prefix: "&8[&aShaCore&8] "
            # Added in a later version
            new-message: "&aHello"
            """;

    @TempDir
    Path folder;

    private static Function<String, InputStream> jar(String text) {
        return path -> new ByteArrayInputStream(text.getBytes(StandardCharsets.UTF_8));
    }

    private static final class TestConfig extends Config {

        private final boolean fromJar;

        TestConfig(Path folder, Function<String, InputStream> resources, boolean fromJar) {
            super(folder.toFile(), "messages.yml", resources, Logger.getAnonymousLogger());
            this.fromJar = fromJar;
        }

        @Override
        protected boolean useDefaultsFromJar() {
            return fromJar;
        }

        @Override
        protected void loadValues() {
        }
    }

    @Test
    void newFilesAreCopiedFromTheJarWithTheirComments() throws Exception {
        TestConfig config = new TestConfig(folder, jar(JAR_FILE), true);
        config.load();

        String saved = Files.readString(folder.resolve("messages.yml"));
        assertTrue(saved.contains("# The chat prefix"), saved);
        assertTrue(saved.contains("# Added in a later version"), saved);
        assertEquals("&aHello", config.getConfig().getString("new-message"));
    }

    @Test
    void theRealMessagesFileKeepsItsLayout() throws Exception {
        String original;
        try (InputStream in = ConfigDefaultsTest.class.getResourceAsStream("/messages.yml")) {
            original = new String(in.readAllBytes(), StandardCharsets.UTF_8);
        }
        TestConfig config = new TestConfig(folder, jar(original), true);
        config.load();
        config.load();

        String saved = Files.readString(folder.resolve("messages.yml"));
        for (String heading : new String[]{"# General", "# Menu editor", "# Item editor", "# Player data"}) {
            assertTrue(saved.contains(heading), heading + " was lost:\n" + saved);
        }
        assertEquals(original.lines().filter(String::isBlank).count(), saved.lines().filter(String::isBlank).count(), saved);
        assertEquals(60, config.getConfig().getKeys(false).size());
    }

    @Test
    void addsNewMessagesWithoutChangingEditedOnes() throws Exception {
        Files.writeString(folder.resolve("messages.yml"), """
                # My own comment
                prefix: "&c[MyServer] "
                """);

        TestConfig config = new TestConfig(folder, jar(JAR_FILE), true);
        config.load();

        assertEquals("&c[MyServer] ", config.getConfig().getString("prefix"));
        String saved = Files.readString(folder.resolve("messages.yml"));
        assertTrue(saved.contains("prefix: '&c[MyServer] '") || saved.contains("prefix: \"&c[MyServer] \""), saved);
        assertTrue(saved.contains("new-message"), saved);
        assertTrue(saved.contains("# My own comment"), saved);
    }

    @Test
    void leavesFilesAloneWithoutJarDefaults() throws Exception {
        Files.writeString(folder.resolve("messages.yml"), "prefix: \"&c[MyServer] \"\n");

        new TestConfig(folder, jar(JAR_FILE), false).load();

        assertFalse(Files.readString(folder.resolve("messages.yml")).contains("new-message"));
    }

    @Test
    void worksWhenTheJarHasNoFile() throws Exception {
        TestConfig config = new TestConfig(folder, path -> null, true);
        config.load();

        assertTrue(Files.exists(folder.resolve("messages.yml")));
        assertTrue(config.getConfig().getKeys(false).isEmpty());
    }
}
