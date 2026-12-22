package dev.sha256.shaCore.menu.event;

import dev.sha256.shaCore.menu.IMenu;

import org.bukkit.entity.Player;
import org.bukkit.event.Cancellable;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.ItemStack;

public class MenuClickEvent extends Event implements Cancellable {

    private static final HandlerList HANDLERS = new HandlerList();

    private final Player player;
    private final IMenu menu;
    private final String menuName;
    private final int slot;
    private final ClickType click;
    private final ItemStack item;
    private boolean cancelled;

    public MenuClickEvent(Player player, IMenu menu, String menuName, int slot, ClickType click, ItemStack item) {
        this.player = player;
        this.menu = menu;
        this.menuName = menuName;
        this.slot = slot;
        this.click = click;
        this.item = item;
    }

    public Player getPlayer() {
        return player;
    }

    public IMenu getMenu() {
        return menu;
    }

    public String getMenuName() {
        return menuName;
    }

    public int getSlot() {
        return slot;
    }

    public ClickType getClick() {
        return click;
    }

    public ItemStack getItem() {
        return item;
    }

    @Override
    public boolean isCancelled() {
        return cancelled;
    }

    @Override
    public void setCancelled(boolean cancelled) {
        this.cancelled = cancelled;
    }

    @Override
    public HandlerList getHandlers() {
        return HANDLERS;
    }

    public static HandlerList getHandlerList() {
        return HANDLERS;
    }
}
