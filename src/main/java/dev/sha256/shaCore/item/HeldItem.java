package dev.sha256.shaCore.item;

import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

public record HeldItem(Player player, int slot) {

    public static HeldItem of(Player player) {
        return new HeldItem(player, player.getInventory().getHeldItemSlot());
    }

    public ItemStack get() {
        ItemStack item = player.getInventory().getItem(slot);
        return ItemEdits.isEditable(item) ? item : null;
    }

    public void set(ItemStack item) {
        player.getInventory().setItem(slot, item);
    }
}
