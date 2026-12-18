package dev.sha256.shaCore.menu;

import dev.sha256.shaCore.config.ConfigManager;
import dev.sha256.shaCore.menu.config.MenuConfig;
import dev.sha256.shaCore.menu.config.ConfigMenu;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.HashMap;
import java.util.Map;

public class MenuRegistry {

    private final JavaPlugin plugin;
    private final ConfigManager configManager;
    private final Map<String, MenuConfig> menus = new HashMap<>();

    public MenuRegistry(JavaPlugin plugin, ConfigManager configManager) {
        this.plugin = plugin;
        this.configManager = configManager;
    }

    public void register(String name) {
        menus.put(name, configManager.register(new MenuConfig(plugin, name)));
    }

    public void open(String name, Player player) {
        MenuConfig config = menus.get(name);
        if(config == null) {
            plugin.getLogger().warning("Menu " + name + " was not registered!");
            return;
        }

        new ConfigMenu(this, config, player).open();
    }

    public JavaPlugin getPlugin() {
        return plugin;
    }
}
