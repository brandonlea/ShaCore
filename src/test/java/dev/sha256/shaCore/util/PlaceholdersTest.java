package dev.sha256.shaCore.util;

import org.bukkit.entity.Player;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Proxy;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class PlaceholdersTest {

    private static final UUID ID = UUID.fromString("00000000-0000-0000-0000-000000000001");

    private final Player player = (Player) Proxy.newProxyInstance(Player.class.getClassLoader(),
            new Class<?>[]{Player.class}, (proxy, method, args) -> switch (method.getName()) {
                case "getName" -> "Steve";
                case "getUniqueId" -> ID;
                default -> throw new UnsupportedOperationException(method.getName());
            });

    @AfterEach
    void cleanUp() {
        Placeholders.unregister("rank");
    }

    @Test
    void replacesBuiltInPlaceholders() {
        assertEquals("Welcome, Steve!", Placeholders.apply(player, "Welcome, %player%!"));
        assertEquals("Steve " + ID, Placeholders.apply(player, "%player% %uuid%"));
    }

    @Test
    void leavesUnknownPlaceholdersAndPlainText() {
        assertEquals("%unknown% stays", Placeholders.apply(player, "%unknown% stays"));
        assertEquals("100% plain", Placeholders.apply(player, "100% plain"));
        assertNull(Placeholders.apply(player, (String) null));
    }

    @Test
    void customPlaceholdersCanBeRegisteredAndRemoved() {
        Placeholders.register("Rank", p -> "VIP");
        assertEquals(List.of("Rank: VIP", "Steve"), Placeholders.apply(player, List.of("Rank: %rank%", "%player%")));

        Placeholders.unregister("rank");
        assertEquals("%rank%", Placeholders.apply(player, "%rank%"));
    }
}
