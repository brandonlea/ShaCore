package dev.sha256.shaCore.menu.event;

import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;

import java.util.Set;

public class MenusLoadEvent extends Event {

    private static final HandlerList HANDLERS = new HandlerList();

    private final Set<String> menuNames;

    public MenusLoadEvent(Set<String> menuNames) {
        this.menuNames = menuNames;
    }

    public Set<String> getMenuNames() {
        return menuNames;
    }

    @Override
    public HandlerList getHandlers() {
        return HANDLERS;
    }

    public static HandlerList getHandlerList() {
        return HANDLERS;
    }
}
