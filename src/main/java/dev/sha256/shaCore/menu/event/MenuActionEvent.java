package dev.sha256.shaCore.menu.event;

import org.bukkit.entity.Player;
import org.bukkit.event.Cancellable;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;

public class MenuActionEvent extends Event implements Cancellable {

    private static final HandlerList HANDLERS = new HandlerList();

    private final Player player;
    private final String menuName;
    private final String action;
    private String value;
    private boolean cancelled;

    public MenuActionEvent(Player player, String menuName, String action, String value) {
        this.player = player;
        this.menuName = menuName;
        this.action = action;
        this.value = value;
    }

    public Player getPlayer() {
        return player;
    }

    public String getMenuName() {
        return menuName;
    }

    public String getAction() {
        return action;
    }

    public String getValue() {
        return value;
    }

    public void setValue(String value) {
        this.value = value;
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
