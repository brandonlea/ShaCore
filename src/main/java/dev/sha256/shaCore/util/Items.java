package dev.sha256.shaCore.util;

import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

public final class Items {

    private Items() {
    }

    public static boolean isGiveable(Material material) {
        return material != null && !material.isAir() && material.isItem();
    }

    public static int count(Player player, Material material) {
        ItemStack plain = new ItemStack(material);
        int count = 0;
        for (ItemStack item : player.getInventory().getStorageContents()) {
            if (item != null && item.isSimilar(plain)) {
                count += item.getAmount();
            }
        }
        return count;
    }

    public static void take(Player player, Material material, int amount) {
        for (int left = amount; left > 0; left -= material.getMaxStackSize()) {
            player.getInventory().removeItem(new ItemStack(material, Math.min(left, material.getMaxStackSize())));
        }
    }

    public static void give(Player player, Material material, int amount) {
        for (int left = amount; left > 0; left -= material.getMaxStackSize()) {
            ItemStack item = new ItemStack(material, Math.min(left, material.getMaxStackSize()));
            player.getInventory().addItem(item).values()
                    .forEach(rest -> player.getWorld().dropItem(player.getLocation(), rest));
        }
    }
}
