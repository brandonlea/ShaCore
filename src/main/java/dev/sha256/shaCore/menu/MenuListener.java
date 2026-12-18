package dev.sha256.shaCore.menu;

import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryDragEvent;

public class MenuListener implements Listener {

    @EventHandler
    public void onclick(InventoryClickEvent e) {
       if(!(e.getInventory().getHolder() instanceof IMenu menu)) {
           return;
       }

       if(menu.cancelClicks()) e.setCancelled(true);

       menu.handleClick(e);
    }



    @EventHandler
    public void onDrag(InventoryDragEvent e) {
        if(e.getInventory().getHolder() instanceof IMenu menu && menu.cancelClicks()) {
            e.setCancelled(true);
        }
    }


}
