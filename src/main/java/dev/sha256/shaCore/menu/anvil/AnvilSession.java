package dev.sha256.shaCore.menu.anvil;

import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.event.inventory.PrepareAnvilEvent;
import org.bukkit.inventory.InventoryView;

public interface AnvilSession {

    boolean matches(InventoryView view);

    void prepare(PrepareAnvilEvent event);

    void click(InventoryClickEvent event);

    default void drag(InventoryDragEvent event) {
        event.setCancelled(true);
    }

    void closed();

    void discard();
}
