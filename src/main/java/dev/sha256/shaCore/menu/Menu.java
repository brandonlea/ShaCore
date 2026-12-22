package dev.sha256.shaCore.menu;

import dev.sha256.shaCore.menu.event.MenuOpenEvent;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;

public abstract class Menu implements IMenu {

    private final String title;
    private final GuiType type;
    private final Inventory inventory;
    private final Player player;

    public Menu(String title, int size, Player player) {
        this(title, GuiType.CHEST, rowsFor(size), player);
    }

    public Menu(String title, GuiType type, int rows, Player player) {
        if (type == GuiType.ANVIL) {
            throw new IllegalArgumentException("Anvil menus are text input, use AnvilInput instead");
        }
        if (type == GuiType.CHEST && (rows < 1 || rows > 6)) {
            throw new IllegalArgumentException("Rows must be between 1 and 6, you have entered " + rows);
        }

        this.title = title;
        this.type = type;
        this.player = player;
        this.inventory = type == GuiType.CHEST
                ? Bukkit.createInventory(this, rows * 9, title)
                : Bukkit.createInventory(this, type.getInventoryType(), title);
    }

    private static int rowsFor(int size) {
        if (size < 9 || size > 54 || size % 9 != 0) {
            throw new IllegalArgumentException("Size must be a multiple of 9 between 9 and 54, you have entered " + size);
        }
        return size / 9;
    }

    protected abstract void setItems();

    @Override
    public void open() {
        MenuOpenEvent event = new MenuOpenEvent(player, this, getMenuName());
        Bukkit.getPluginManager().callEvent(event);
        if (event.isCancelled()) {
            return;
        }
        update();
        player.openInventory(inventory);
    }

    @Override
    public void close() {
        if (player.getOpenInventory().getTopInventory().getHolder() == this) {
            player.closeInventory();
        }
    }

    @Override
    public void update() {
        inventory.clear();
        setItems();
    }

    @Override
    public Inventory getInventory() {
        return inventory;
    }

    @Override
    public Player getPlayer() {
        return player;
    }

    @Override
    public String getTitle() {
        return title;
    }

    public GuiType getType() {
        return type;
    }

    public int getSize() {
        return inventory.getSize();
    }
}
