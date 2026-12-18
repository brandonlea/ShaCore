package dev.sha256.shaCore.menu;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;

public abstract class Menu implements IMenu {

    private final String title;
    private final int size;
    private final Inventory menu;

    private final Player player;

    public Menu(String title, int size, Player player){

        if(size < 9 || size > 54 || size % 9 != 0) {
            throw new IllegalArgumentException("Size must be between 9 and 54, you have entered " + size);
        }

        this.title = title;
        this.size = size;
        this.player = player;

        menu = Bukkit.createInventory(this, size, title);
    }

    protected abstract void setItems();


    @Override
    public void open() {
        update();
        player.openInventory(menu);
    }

    @Override
    public void close() {
        if(player.getOpenInventory().getTopInventory().getHolder() == this) {
            player.closeInventory();
        }
    }

    @Override
    public void update() {
        //Updating Menu every time.
        menu.clear();
        setItems();
    }

    @Override
    public Inventory getInventory() {
        return menu;
    }

    @Override
    public Player getPlayer() {
        return player;
    }

    @Override
    public String getTitle() {
        return title;
    }

    public int getSize() {
        return size;
    }
}
