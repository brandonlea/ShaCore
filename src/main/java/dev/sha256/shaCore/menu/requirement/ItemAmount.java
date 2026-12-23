package dev.sha256.shaCore.menu.requirement;

import org.bukkit.Material;

import java.util.Locale;

public record ItemAmount(Material material, int amount) {

    public static ItemAmount parse(String text) {
        String[] parts = text.trim().split("\\s+");
        Material material = Material.matchMaterial(parts[0]);
        if (material == null || parts.length > 2) {
            return null;
        }
        if (parts.length == 1) {
            return new ItemAmount(material, 1);
        }
        try {
            int amount = Integer.parseInt(parts[1]);
            return amount < 1 ? null : new ItemAmount(material, amount);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    public String itemName() {
        return material.name().toLowerCase(Locale.ROOT).replace('_', ' ');
    }
}
