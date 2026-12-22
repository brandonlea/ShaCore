package dev.sha256.shaCore.menu;

import dev.sha256.shaCore.menu.event.MenuCloseEvent;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.inventory.InventoryDragEvent;

public class MenuListener implements Listener {

    @EventHandler
    public void onClick(InventoryClickEvent e) {
        if (!(e.getInventory().getHolder() instanceof IMenu menu)) {
            return;
        }

        if (menu.cancelClicks()) {
            e.setCancelled(true);
        }

        menu.handleClick(e);
    }

    @EventHandler
    public void onDrag(InventoryDragEvent e) {
        if (!(e.getInventory().getHolder() instanceof IMenu menu)) {
            return;
        }

        if (menu.cancelClicks()) {
            e.setCancelled(true);
        }

        menu.handleDrag(e);
    }

    @EventHandler
    public void onClose(InventoryCloseEvent e) {
        if (e.getInventory().getHolder() instanceof IMenu menu) {
            menu.onClose(e);
            if (e.getPlayer() instanceof Player player) {
                Bukkit.getPluginManager().callEvent(new MenuCloseEvent(player, menu, menu.getMenuName()));
            }
        }
    }
}
