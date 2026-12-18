package dev.sha256.shaCore.item;

import dev.sha256.shaCore.util.ColorUtil;
import org.bukkit.NamespacedKey;
import org.bukkit.Registry;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.function.Consumer;
import java.util.stream.StreamSupport;

public final class ItemEdits {

    private ItemEdits() {
    }

    public static boolean isEditable(ItemStack item) {
        return item != null && !item.getType().isAir() && item.getItemMeta() != null;
    }

    public static ItemStack edit(ItemStack item, Consumer<ItemMeta> change) {
        ItemStack copy = item.clone();
        ItemMeta meta = copy.getItemMeta();
        change.accept(meta);
        copy.setItemMeta(meta);
        return copy;
    }

    public static ItemStack setName(ItemStack item, String name) {
        return edit(item, meta -> meta.setDisplayName(name == null || name.isBlank() ? null : ColorUtil.color(name)));
    }

    public static List<String> getLore(ItemStack item) {
        ItemMeta meta = item.getItemMeta();
        return meta != null && meta.hasLore() ? new ArrayList<>(meta.getLore()) : new ArrayList<>();
    }

    public static ItemStack setLore(ItemStack item, List<String> lore) {
        return edit(item, meta -> meta.setLore(lore.isEmpty() ? null : lore));
    }

    public static ItemStack addLore(ItemStack item, String line) {
        List<String> lore = getLore(item);
        lore.add(ColorUtil.color(line));
        return setLore(item, lore);
    }

    public static ItemStack setLoreLine(ItemStack item, int line, String text) {
        List<String> lore = getLore(item);
        if (line < 1 || line > lore.size()) {
            throw new IndexOutOfBoundsException(line);
        }
        lore.set(line - 1, ColorUtil.color(text));
        return setLore(item, lore);
    }

    public static ItemStack removeLoreLine(ItemStack item, int line) {
        List<String> lore = getLore(item);
        if (line < 1 || line > lore.size()) {
            throw new IndexOutOfBoundsException(line);
        }
        lore.remove(line - 1);
        return setLore(item, lore);
    }

    public static ItemStack setEnchant(ItemStack item, Enchantment enchantment, int level) {
        return edit(item, meta -> {
            if (level <= 0) {
                meta.removeEnchant(enchantment);
            } else {
                meta.addEnchant(enchantment, level, true);
            }
        });
    }

    public static int getEnchant(ItemStack item, Enchantment enchantment) {
        ItemMeta meta = item.getItemMeta();
        return meta == null ? 0 : meta.getEnchantLevel(enchantment);
    }

    public static ItemStack toggleGlow(ItemStack item) {
        return edit(item, meta -> meta.setEnchantmentGlintOverride(
                meta.hasEnchantmentGlintOverride() && meta.getEnchantmentGlintOverride() ? null : true));
    }

    public static boolean hasGlow(ItemStack item) {
        ItemMeta meta = item.getItemMeta();
        return meta != null && meta.hasEnchantmentGlintOverride() && meta.getEnchantmentGlintOverride();
    }

    public static ItemStack toggleUnbreakable(ItemStack item) {
        return edit(item, meta -> meta.setUnbreakable(!meta.isUnbreakable()));
    }

    public static ItemStack toggleHideFlags(ItemStack item) {
        return edit(item, meta -> {
            if (meta.getItemFlags().isEmpty()) {
                meta.addItemFlags(ItemFlag.values());
            } else {
                meta.removeItemFlags(ItemFlag.values());
            }
        });
    }

    public static ItemStack setAmount(ItemStack item, int amount) {
        ItemStack copy = item.clone();
        copy.setAmount(Math.max(1, Math.min(item.getMaxStackSize(), amount)));
        return copy;
    }

    public static List<Enchantment> enchantments() {
        return StreamSupport.stream(Registry.ENCHANTMENT.spliterator(), false)
                .sorted(Comparator.comparing(enchantment -> enchantment.getKeyOrThrow().getKey()))
                .toList();
    }

    public static Enchantment findEnchantment(String name) {
        NamespacedKey key = NamespacedKey.fromString(name.toLowerCase(Locale.ROOT));
        return key == null ? null : Registry.ENCHANTMENT.get(key);
    }

    public static String enchantmentId(Enchantment enchantment) {
        return enchantment.getKeyOrThrow().getKey();
    }

    public static String prettyName(String id) {
        return String.join(" ", Arrays.stream(id.split("_"))
                .filter(word -> !word.isEmpty())
                .map(word -> Character.toUpperCase(word.charAt(0)) + word.substring(1).toLowerCase(Locale.ROOT))
                .toList());
    }
}
