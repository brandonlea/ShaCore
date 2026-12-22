package dev.sha256.shaCore.core;

import dev.sha256.shaCore.config.Config;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.List;

public class CoreConfig extends Config {

    private int autosaveMinutes;
    private List<String> disabledModules = List.of();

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
    }

    public int getAutosaveMinutes() {
        return autosaveMinutes;
    }

    public List<String> getDisabledModules() {
        return disabledModules;
    }
}
