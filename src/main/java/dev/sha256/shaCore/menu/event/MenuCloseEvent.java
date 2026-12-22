package dev.sha256.shaCore.menu.event;

import dev.sha256.shaCore.menu.IMenu;

import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;

public class MenuCloseEvent extends Event {

    private static final HandlerList HANDLERS = new HandlerList();

    private final Player player;
    private final IMenu menu;
    private final String menuName;

    public MenuCloseEvent(Player player, IMenu menu, String menuName) {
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
    public HandlerList getHandlers() {
        return HANDLERS;
    }

    public static HandlerList getHandlerList() {
        return HANDLERS;
    }
}
