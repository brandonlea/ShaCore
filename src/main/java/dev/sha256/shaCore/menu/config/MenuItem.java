package dev.sha256.shaCore.menu.config;

import org.bukkit.inventory.ItemStack;

public record MenuItem(int slot, ItemStack item, String action) {
}
