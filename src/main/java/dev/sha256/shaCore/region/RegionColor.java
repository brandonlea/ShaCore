package dev.sha256.shaCore.region;

import org.bukkit.Color;
import org.bukkit.Material;

public enum RegionColor {

    GREEN("&aGreen", 0x55FF55, Material.LIME_DYE),
    AQUA("&bAqua", 0x55FFFF, Material.LIGHT_BLUE_DYE),
    BLUE("&9Blue", 0x5555FF, Material.BLUE_DYE),
    PURPLE("&5Purple", 0xAA00AA, Material.PURPLE_DYE),
    PINK("&dPink", 0xFF55FF, Material.PINK_DYE),
    RED("&cRed", 0xFF5555, Material.RED_DYE),
    ORANGE("&6Orange", 0xFFAA00, Material.ORANGE_DYE),
    WHITE("&fWhite", 0xFFFFFF, Material.WHITE_DYE);

    private final String label;
    private final int rgb;
    private final Material icon;

    RegionColor(String label, int rgb, Material icon) {
        this.label = label;
        this.rgb = rgb;
        this.icon = icon;
    }

    public String label() {
        return label;
    }

    public Material icon() {
        return icon;
    }

    public String hex() {
        return String.format("#%06x", rgb);
    }

    public static Color parse(String text) {
        if (text == null || !text.matches("#?[0-9a-fA-F]{6}")) {
            return null;
        }
        return Color.fromRGB(Integer.parseInt(text.replace("#", ""), 16));
    }

    public static RegionColor of(String hex) {
        for (RegionColor color : values()) {
            if (color.hex().equalsIgnoreCase(hex)) {
                return color;
            }
        }
        return null;
    }

    public static RegionColor after(String hex) {
        RegionColor color = of(hex);
        return color == null ? values()[0] : values()[(color.ordinal() + 1) % values().length];
    }
}
