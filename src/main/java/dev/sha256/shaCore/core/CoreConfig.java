package dev.sha256.shaCore.core;

import dev.sha256.shaCore.config.Config;
import dev.sha256.shaCore.region.RegionColor;
import org.bukkit.Color;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.List;

public class CoreConfig extends Config {

    private static final Color DEFAULT_REGION_COLOR = Color.fromRGB(0x55FF55);

    private int autosaveMinutes;
    private List<String> disabledModules = List.of();
    private boolean regionShownOnEnter;
    private int regionShowSeconds;
    private Color regionColor = DEFAULT_REGION_COLOR;

    public CoreConfig(JavaPlugin plugin) {
        super(plugin, "config.yml");
    }

    @Override
    protected boolean useDefaultsFromJar() {
        return true;
    }

    @Override
    protected void loadValues() {
        autosaveMinutes = Math.max(1, getConfig().getInt("player-data.autosave-minutes", 5));
        disabledModules = List.copyOf(getConfig().getStringList("modules.disabled"));
        regionShownOnEnter = getConfig().getBoolean("regions.show-on-enter", true);
        regionShowSeconds = Math.max(1, getConfig().getInt("regions.show-seconds", 10));
        regionColor = readColor(getConfig().getString("regions.color", ""));
    }

    private Color readColor(String text) {
        Color color = RegionColor.parse(text);
        if (color != null) {
            return color;
        }
        getLogger().warning("regions.color in config.yml should be a hex colour such as #55ff55");
        return DEFAULT_REGION_COLOR;
    }

    public int getAutosaveMinutes() {
        return autosaveMinutes;
    }

    public List<String> getDisabledModules() {
        return disabledModules;
    }

    public boolean isRegionShownOnEnter() {
        return regionShownOnEnter;
    }

    public int getRegionShowSeconds() {
        return regionShowSeconds;
    }

    public Color getRegionColor() {
        return regionColor;
    }
}
