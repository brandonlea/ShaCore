package dev.sha256.shaCore.menu.config;

import org.bukkit.configuration.file.YamlConfiguration;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class MenuRequirementsTest {

    private static List<String> read(String yaml) throws Exception {
        YamlConfiguration config = new YamlConfiguration();
        config.loadFromString(yaml);
        return MenuConfig.readLines(config, "requirements");
    }

    @Test
    void readsAList() throws Exception {
        assertEquals(List.of("has-money:500", "has-permission:shop.vip"),
                read("requirements:\n  - \"has-money:500\"\n  - \" has-permission:shop.vip \"\n"));
    }

    @Test
    void readsASingleLine() throws Exception {
        assertEquals(List.of("has-money:500", "has-permission:shop.vip"),
                read("requirements: \"has-money:500; has-permission:shop.vip\"\n"));
    }

    @Test
    void menusNeedNothingByDefault() throws Exception {
        assertEquals(List.of(), read("title: Shop\n"));
        assertEquals(List.of(), read("requirements: none\n"));
    }
}
