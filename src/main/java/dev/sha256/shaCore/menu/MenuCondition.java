package dev.sha256.shaCore.menu;

import org.bukkit.entity.Player;

@FunctionalInterface
public interface MenuCondition {

    boolean test(Player player, String value);
}
