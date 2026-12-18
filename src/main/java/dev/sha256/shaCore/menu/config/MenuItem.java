package dev.sha256.shaCore.menu.config;

import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

public record MenuItem(int slot, ItemStack item, ClickActions actions, String permission,
                       ItemStack lockedItem, boolean hideLocked, long cooldownMillis) {

    public boolean canUse(Player player) {
        return permission == null || permission.isBlank() || player.hasPermission(permission);
    }
}
