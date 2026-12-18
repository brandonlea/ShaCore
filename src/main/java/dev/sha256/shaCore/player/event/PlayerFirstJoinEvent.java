package dev.sha256.shaCore.player.event;

import dev.sha256.shaCore.player.PlayerData;
import org.bukkit.entity.Player;
import org.bukkit.event.HandlerList;
import org.bukkit.event.player.PlayerEvent;

public class PlayerFirstJoinEvent extends PlayerEvent {

    private static final HandlerList HANDLERS = new HandlerList();

    private final PlayerData data;

    public PlayerFirstJoinEvent(Player player, PlayerData data) {
        super(player);
        this.data = data;
    }

    public PlayerData getData() {
        return data;
    }

    @Override
    public HandlerList getHandlers() {
        return HANDLERS;
    }

    public static HandlerList getHandlerList() {
        return HANDLERS;
    }
}
