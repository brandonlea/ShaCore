package dev.sha256.shaCore.core.event;

import org.bukkit.command.CommandSender;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;

public class ShaCoreReloadEvent extends Event {

    private static final HandlerList HANDLERS = new HandlerList();

    private final CommandSender sender;

    public ShaCoreReloadEvent(CommandSender sender) {
        this.sender = sender;
    }

    public CommandSender getSender() {
        return sender;
    }

    @Override
    public HandlerList getHandlers() {
        return HANDLERS;
    }

    public static HandlerList getHandlerList() {
        return HANDLERS;
    }
}
