package dev.sha256.shaCore.player;

import dev.sha256.shaCore.config.Config;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.UUID;

public class PlayerData extends Config {

    private final UUID uuid;
    private String name;
    private long firstJoin;
    private long lastJoin;

    public PlayerData(JavaPlugin plugin, UUID uuid) {
        super(plugin, "players/" + uuid + ".yml");
        this.uuid = uuid;
    }

    @Override
    protected void setDefaults() {
        getConfig().addDefault("first-join", System.currentTimeMillis());
    }

    @Override
    protected void loadValues() {
        name = getConfig().getString("name", "");
        firstJoin = getConfig().getLong("first-join");
        lastJoin = getConfig().getLong("last-join", firstJoin);
    }

    public ConfigurationSection section(String key) {
        ConfigurationSection section = getConfig().getConfigurationSection(key);
        return section != null ? section : getConfig().createSection(key);
    }

    void joined(String name) {
        this.name = name;
        this.lastJoin = System.currentTimeMillis();
        getConfig().set("name", name);
        getConfig().set("last-join", lastJoin);
    }

    String snapshot() {
        return getConfig().saveToString();
    }

    public UUID getUuid() {
        return uuid;
    }

    public String getName() {
        return name;
    }

    public long getFirstJoin() {
        return firstJoin;
    }

    public long getLastJoin() {
        return lastJoin;
    }
}
