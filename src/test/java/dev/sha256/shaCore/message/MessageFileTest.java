package dev.sha256.shaCore.message;

import dev.sha256.shaCore.config.IConfig;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.junit.jupiter.api.Test;

import java.io.File;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class MessageFileTest {

    private static IConfig config(String yaml) throws Exception {
        YamlConfiguration loaded = new YamlConfiguration();
        loaded.loadFromString(yaml);
        return new IConfig() {
            @Override
            public void load() {
            }

            @Override
            public void save() {
            }

            @Override
            public void reload() {
            }

            @Override
            public FileConfiguration getConfig() {
                return loaded;
            }

            @Override
            public File getFile() {
                return null;
            }
        };
    }

    private static final String YAML = """
            menu:
              title: "Homes of {player}"
              lore:
                - "World: {world}"
                - "Plain line"
            messages:
              prefix: "[Homes] "
              teleported: "Welcome to {home}."
            """;

    @Test
    void fillsEveryPlaceholder() {
        assertEquals("a b a", MessageFile.fill("{x} {y} {x}", "x", "a", "y", "b"));
    }

    @Test
    void ignoresAPlaceholderWithNoValue() {
        assertEquals("{x}", MessageFile.fill("{x}", "x"));
    }

    @Test
    void readsAnyPath() throws Exception {
        MessageFile file = new MessageFile(config(YAML));
        assertEquals("Homes of Steve", file.text("menu.title", "player", "Steve"));
        assertEquals(List.of("World: world", "Plain line"), file.lines("menu.lore", "world", "world"));
    }

    @Test
    void messagesComeFromTheirSectionWithThePrefix() throws Exception {
        MessageFile file = new MessageFile(config(YAML));
        assertEquals("Welcome to base.", file.message("teleported", "home", "base"));
        assertEquals("[Homes] Welcome to base.", file.prefixed("teleported", "home", "base"));
    }

    @Test
    void aMissingMessageShowsItsKey() throws Exception {
        MessageFile file = new MessageFile(config(YAML));
        assertEquals("messages.missing", file.message("missing"));
    }

    @Test
    void canUseTheTopOfTheFile() throws Exception {
        MessageFile file = new MessageFile(config("prefix: \"> \"\nhello: \"Hi\"\n"), "");
        assertEquals("> Hi", file.prefixed("hello"));
    }
}
