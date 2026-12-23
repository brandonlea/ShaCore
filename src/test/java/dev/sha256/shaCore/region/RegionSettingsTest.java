package dev.sha256.shaCore.region;

import org.bukkit.Color;
import org.bukkit.configuration.file.YamlConfiguration;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RegionSettingsTest {

    @Test
    void cooldownsLastForTheirWholeTime() {
        YamlConfiguration data = new YamlConfiguration();
        assertTrue(RegionCooldowns.tryStart(data, "market.enter", 60, 1_000_000));
        assertFalse(RegionCooldowns.tryStart(data, "market.enter", 60, 1_059_999));
        assertTrue(RegionCooldowns.tryStart(data, "market.enter", 60, 1_060_000));
    }

    @Test
    void enterAndLeaveHaveTheirOwnCooldown() {
        YamlConfiguration data = new YamlConfiguration();
        assertTrue(RegionCooldowns.tryStart(data, "market.enter", 60, 1_000_000));
        assertTrue(RegionCooldowns.tryStart(data, "market.leave", 60, 1_000_000));
    }

    @Test
    void coloursGoRound() {
        assertEquals(RegionColor.GREEN, RegionColor.after(null));
        assertEquals(RegionColor.AQUA, RegionColor.after(RegionColor.GREEN.hex()));
        assertEquals(RegionColor.GREEN, RegionColor.after(RegionColor.WHITE.hex()));
        assertEquals(Color.fromRGB(0x55FF55), RegionColor.parse(RegionColor.GREEN.hex()));
        assertNull(RegionColor.parse("green"));
    }
}
