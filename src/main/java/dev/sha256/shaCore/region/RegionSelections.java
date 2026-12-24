package dev.sha256.shaCore.region;

import dev.sha256.shaCore.util.ItemBuilder;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

public class RegionSelections {

    private static final class Corners {
        private Block first;
        private Block second;
    }

    private final NamespacedKey wandKey;
    private final Map<UUID, Corners> selected = new HashMap<>();

    RegionSelections(JavaPlugin plugin) {
        this.wandKey = new NamespacedKey(plugin, "region_wand");
    }

    public ItemStack createWand(String name, String... lore) {
        ItemStack wand = new ItemBuilder(Material.BLAZE_ROD).name(name).lore(lore).glow().build();
        ItemMeta meta = wand.getItemMeta();
        meta.getPersistentDataContainer().set(wandKey, PersistentDataType.BYTE, (byte) 1);
        wand.setItemMeta(meta);
        return wand;
    }

    public boolean isWand(ItemStack item) {
        return item != null && item.getType() == Material.BLAZE_ROD && item.hasItemMeta()
                && item.getItemMeta().getPersistentDataContainer().has(wandKey, PersistentDataType.BYTE);
    }

    public void set(Player player, int corner, Block block) {
        Corners corners = selected.computeIfAbsent(player.getUniqueId(), id -> new Corners());
        Block other = corner == 1 ? corners.second : corners.first;
        if (other != null && !other.getWorld().equals(block.getWorld())) {
            other = null;
        }
        corners.first = corner == 1 ? block : other;
        corners.second = corner == 1 ? other : block;
    }

    public Optional<Region> get(Player player, String name) {
        Corners corners = selected.get(player.getUniqueId());
        if (corners == null || corners.first == null || corners.second == null) {
            return Optional.empty();
        }
        return Optional.of(Region.between(name, corners.first, corners.second));
    }

    public Optional<Region> get(Player player, String name, boolean full) {
        Region region = get(player, name).orElse(null);
        World world = region == null ? null : Bukkit.getWorld(region.world());
        if (world == null) {
            return Optional.empty();
        }
        return Optional.of(full ? region.withHeight(world.getMinHeight(), world.getMaxHeight() - 1) : region);
    }

    public void clear(Player player) {
        selected.remove(player.getUniqueId());
    }

    Region preview(Player player) {
        Corners corners = selected.get(player.getUniqueId());
        if (corners == null || !isWand(player.getInventory().getItemInMainHand())) {
            return null;
        }
        Block first = corners.first == null ? corners.second : corners.first;
        Block second = corners.second == null ? corners.first : corners.second;
        return Region.between("selection", first, second);
    }
}
