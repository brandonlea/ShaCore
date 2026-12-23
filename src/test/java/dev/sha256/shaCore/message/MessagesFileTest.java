package dev.sha256.shaCore.message;

import org.bukkit.configuration.file.YamlConfiguration;
import org.junit.jupiter.api.Test;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MessagesFileTest {

    private static YamlConfiguration load(String name) throws Exception {
        try (InputStream in = MessagesFileTest.class.getResourceAsStream("/" + name)) {
            assertNotNull(in, name + " is missing from the jar");
            return YamlConfiguration.loadConfiguration(new InputStreamReader(in, StandardCharsets.UTF_8));
        }
    }

    @Test
    void messagesFileHasEveryMessageAsText() throws Exception {
        YamlConfiguration messages = load("messages.yml");
        assertEquals(87, messages.getKeys(false).size());
        for (String key : messages.getKeys(false)) {
            assertTrue(messages.isString(key), key + " should be text");
        }
        assertEquals("&8[&a&lShaCore&8] &7", messages.getString("prefix"));
        assertEquals("dd/MM/yyyy", messages.getString("date-format"));
    }

    @Test
    void configFileHasItsSettings() throws Exception {
        YamlConfiguration config = load("config.yml");
        assertEquals(5, config.getInt("player-data.autosave-minutes"));
        assertTrue(config.getStringList("modules.disabled").isEmpty());
    }
}
