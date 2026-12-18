package dev.sha256.shaCore.menu.anvil;

import org.bukkit.entity.Player;
import org.bukkit.inventory.InventoryView;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public final class AnvilSessions {

    private static final Map<UUID, AnvilSession> OPEN = new HashMap<>();

    private AnvilSessions() {
    }

    public static void start(Player player, AnvilSession session) {
        AnvilSession previous = OPEN.put(player.getUniqueId(), session);
        if (previous != null && previous != session) {
            previous.discard();
        }
    }

    public static void end(Player player, AnvilSession session) {
        OPEN.remove(player.getUniqueId(), session);
    }

    public static AnvilSession find(UUID uuid, InventoryView view) {
        AnvilSession session = OPEN.get(uuid);
        return session != null && session.matches(view) ? session : null;
    }

    static AnvilSession remove(UUID uuid) {
        return OPEN.remove(uuid);
    }
}
