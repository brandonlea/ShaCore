package dev.sha256.shaCore.menu;

import org.bukkit.entity.Player;

@FunctionalInterface
public interface MenuAction {

    void run(Player player, String value);
}
