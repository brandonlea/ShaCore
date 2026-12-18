package dev.sha256.shaCore.menu.anvil;

import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.event.inventory.PrepareAnvilEvent;
import org.bukkit.event.player.PlayerQuitEvent;

public class AnvilListener implements Listener {

    @EventHandler
    public void onPrepare(PrepareAnvilEvent event) {
        AnvilSession session = AnvilSessions.find(event.getView().getPlayer().getUniqueId(), event.getView());
        if (session != null) {
            session.prepare(event);
        }
    }

    @EventHandler
    public void onClick(InventoryClickEvent event) {
        AnvilSession session = AnvilSessions.find(event.getWhoClicked().getUniqueId(), event.getView());
        if (session != null) {
            session.click(event);
        }
    }

    @EventHandler
    public void onDrag(InventoryDragEvent event) {
        AnvilSession session = AnvilSessions.find(event.getWhoClicked().getUniqueId(), event.getView());
        if (session != null) {
            session.drag(event);
        }
    }

    @EventHandler
    public void onClose(InventoryCloseEvent event) {
        AnvilSession session = AnvilSessions.find(event.getPlayer().getUniqueId(), event.getView());
        if (session != null) {
            session.closed();
        }
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        AnvilSession session = AnvilSessions.remove(event.getPlayer().getUniqueId());
        if (session != null) {
            session.closed();
        }
    }
}
