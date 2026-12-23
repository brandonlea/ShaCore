package dev.sha256.shaCore.menu.requirement;

import dev.sha256.shaCore.menu.MenuCondition;
import org.bukkit.entity.Player;

public interface MenuRequirement extends MenuCondition {

    boolean check(Player player, String value);

    String describe(Player player, String value);

    void deny(Player player, String value);

    default boolean take(Player player, String value) {
        return true;
    }

    @Override
    default boolean test(Player player, String value) {
        if (check(player, value) && take(player, value)) {
            return true;
        }
        deny(player, value);
        return false;
    }
}
