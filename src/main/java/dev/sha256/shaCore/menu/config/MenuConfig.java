package dev.sha256.shaCore.menu.config;

import dev.sha256.shaCore.config.Config;
import dev.sha256.shaCore.util.ItemBuilder;
import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;

import static dev.sha256.shaCore.util.ColorUtil.color;

import java.util.HashMap;
import java.util.Map;

public class MenuConfig extends Config {

    private String title;
    private int size;
    private final Map<Integer, MenuItem>  items = new HashMap<>();

    public MenuConfig(JavaPlugin plugin, String name) {
        super(plugin, "menus/" + name + ".yml");
    }

    @Override
    protected void loadValues() {
        title = color(getConfig().getString("title", "Menu"));
        size = Math.max(1, Math.min(6, getConfig().getInt("rows", 3))) * 9;
        items.clear();
        ConfigurationSection section = getConfig().getConfigurationSection("items");

        if(section == null) return;

        for(String key : section.getKeys(false)) {
            ConfigurationSection s = section.getConfigurationSection(key);
            Material material = Material.matchMaterial(s.getString("material", "STONE"));
            if(material == null) {
                getLogger().warning("Material not found: " + key);
                continue;
            }

            ItemBuilder builder = new ItemBuilder(material).lore(s.getStringList("lore"));
            if(s.contains("name")) {
                builder.name(s.getString("name"));
            }
            ItemStack item = builder.build();

            int slot = s.getInt("slot");
            items.put(slot, new MenuItem(slot, item, s.getString("action", "")));
        }
    }
    public String getTitle() {
        return title;
    }

    public int getSize() {
        return size;
    }

    public Map<Integer, MenuItem> getItems() {
        return items;
    }
}
