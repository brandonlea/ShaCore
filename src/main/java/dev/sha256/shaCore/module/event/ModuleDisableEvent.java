package dev.sha256.shaCore.module.event;

import dev.sha256.shaCore.module.Module;

import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;

public class ModuleDisableEvent extends Event {

    private static final HandlerList HANDLERS = new HandlerList();

    private final Module module;

    public ModuleDisableEvent(Module module) {
        this.module = module;
    }

    public Module getModule() {
        return module;
    }

    @Override
    public HandlerList getHandlers() {
        return HANDLERS;
    }

    public static HandlerList getHandlerList() {
        return HANDLERS;
    }
}
