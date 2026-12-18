package dev.sha256.shaCore.menu.config;

import dev.sha256.shaCore.menu.Menu;
import dev.sha256.shaCore.menu.MenuRegistry;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryDragEvent;

public class ConfigMenu extends Menu {

    private final MenuRegistry registry;
    private final MenuConfig menuConfig;

    public ConfigMenu(MenuRegistry registry, MenuConfig menuConfig, Player player) {
        super(menuConfig.getTitle(), menuConfig.getSize(),  player);
        this.registry = registry;
        this.menuConfig = menuConfig;
    }

    @Override
    protected void setItems() {
        for(MenuItem item : menuConfig.getItems().values()) {
            getInventory().setItem(item.slot(), item.item().clone());
        }
    }

    @Override
    public void handleClick(InventoryClickEvent event) {
        MenuItem item = menuConfig.getItems().get(event.getRawSlot());
        if(item == null || item.action().isBlank()) {
            return;
        }

        String[] parts = item.action().split(":", 2);
        String value = parts.length > 1 ? parts[1] : "";
        Player player = getPlayer();

        Bukkit.getScheduler().runTask(registry.getPlugin(), () -> {
            switch (parts[0].toLowerCase()) {
                case "close" -> close();
                case "command" -> player.performCommand(value);
                case "open" -> registry.open(value, player);
                default -> registry.getPlugin().getLogger().warning("Unknown command: " + item.action());
            }
        });
    }

    @Override
    public void handleDrag(InventoryDragEvent event) {

    }
}
