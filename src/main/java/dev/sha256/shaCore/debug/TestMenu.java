package dev.sha256.shaCore.debug;

import dev.sha256.shaCore.menu.Menu;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.inventory.ItemStack;

public class TestMenu extends Menu {

    public TestMenu(Player player) {
        super("Test Menu", 9 * 2, player);
    }

    @Override
    protected void setItems() {
        getInventory().addItem(new ItemStack(Material.BLACK_STAINED_GLASS_PANE));
    }

    @Override
    public void handleClick(InventoryClickEvent event) {

    }

    @Override
    public void handleDrag(InventoryDragEvent event) {

    }
}
