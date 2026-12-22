package dev.sha256.shaCore.menu;

import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.inventory.InventoryHolder;

public interface IMenu extends InventoryHolder {

    void open();
    void close();
    void update();

    void handleClick(InventoryClickEvent event);
    void handleDrag(InventoryDragEvent event);

    default void onClose(InventoryCloseEvent event) {
    }

    default String getMenuName() {
        return null;
    }

    default boolean cancelClicks() {
        return true;
    }

    Player getPlayer();
    String getTitle();
}
