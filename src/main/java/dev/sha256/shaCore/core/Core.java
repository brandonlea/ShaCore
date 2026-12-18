package dev.sha256.shaCore.core;

import org.bukkit.Bukkit;
import org.bukkit.plugin.java.JavaPlugin;

public class Core {

    private final String name;
    private final double version;
    private final JavaPlugin plugin;

    public Core(String name, double version, JavaPlugin plugin) {
        this.name = name;
        this.version = version;
        this.plugin = plugin;
    }

    public void start() {
        Bukkit.getLogger().info("Starting Core");
        Bukkit.getLogger().info("Core " + this.name + " version " + this.version);
        // Add more things in the future.
    }

    public void stop() {
        Bukkit.getLogger().info("Stopping Core");
    }

    public String getName() {
        return name;
    }

    public double getVersion() {
        return version;
    }

    public JavaPlugin getPlugin() {
        return plugin;
    }
}
