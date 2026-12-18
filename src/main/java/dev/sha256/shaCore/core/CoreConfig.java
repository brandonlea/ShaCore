package dev.sha256.shaCore.core;

import dev.sha256.shaCore.config.Config;
import org.bukkit.plugin.java.JavaPlugin;

public class CoreConfig extends Config {

    private String prefix;

    public CoreConfig(JavaPlugin plugin) {
        super(plugin, "config.yml");
    }

    @Override
    protected void setDefaults() {
        getConfig().addDefault("prefix", "&8[&a&lShaCore&8] ");
    }

    @Override
    protected void loadValues() {
        prefix = getConfig().getString("prefix");
    }

    public String getPrefix() {
        return prefix;
    }
}
