package dev.sha256.shaCore.menu.event;

import dev.sha256.shaCore.menu.IMenu;

import org.bukkit.entity.Player;
import org.bukkit.event.Cancellable;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;

public class MenuOpenEvent extends Event implements Cancellable {

    private static final HandlerList HANDLERS = new HandlerList();

    private final Player player;
    private final IMenu menu;
    private final String menuName;
    private boolean cancelled;

    public MenuOpenEvent(Player player, IMenu menu, String menuName) {
        this.player = player;
        this.menu = menu;
        this.menuName = menuName;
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
