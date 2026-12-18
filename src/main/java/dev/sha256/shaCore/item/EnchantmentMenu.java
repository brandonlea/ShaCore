package dev.sha256.shaCore.item;

import dev.sha256.shaCore.menu.PaginatedMenu;
import dev.sha256.shaCore.message.Messages;
import dev.sha256.shaCore.util.ItemBuilder;
import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.List;

public class EnchantmentMenu extends PaginatedMenu<Enchantment> {

    private static final int MAX_LEVEL = 255;

    private final ItemEditorMenu editor;
    private final HeldItem held;
    private final Messages messages;

    public EnchantmentMenu(ItemEditorMenu editor, HeldItem held, Messages messages) {
        super(messages.raw("item-enchant-title"), 6, held.player());
        this.editor = editor;
        this.held = held;
        this.messages = messages;
    }

    @Override
    protected List<Enchantment> getEntries() {
        return ItemEdits.enchantments();
    }

    @Override
    protected ItemStack createItem(Enchantment enchantment) {
        ItemStack item = held.get();
        int level = item == null ? 0 : ItemEdits.getEnchant(item, enchantment);
        boolean fits = item != null && enchantment.canEnchantItem(item);

        List<String> lore = new ArrayList<>();
        lore.add("&7Level: " + (level > 0 ? "&a" + level : "&8none") + " &7(normal max " + enchantment.getMaxLevel() + ")");
        if (!fits) {
            lore.add("&8Not normally allowed on this item");
        }
        lore.add("");
        lore.add("&aLeft-click &7+1, &cright-click &7-1");
        lore.add("&aShift-left &7normal max, &cshift-right &7remove");

        ItemBuilder builder = new ItemBuilder(level > 0 ? Material.ENCHANTED_BOOK : Material.BOOK)
                .name((fits ? "&e" : "&7") + ItemEdits.prettyName(ItemEdits.enchantmentId(enchantment)))
                .lore(lore)
                .flags(ItemFlag.values());
        if (level > 0) {
            builder.glow();
        }
        return builder.build();
    }

    @Override
    protected void onEntryClick(Enchantment enchantment, InventoryClickEvent event) {
        ItemStack item = held.get();
        if (item == null) {
            messages.send(getPlayer(), "item-no-item");
            later(() -> getPlayer().closeInventory());
            return;
        }
        int level = ItemEdits.getEnchant(item, enchantment);
        int next = switch (event.getClick()) {
            case SHIFT_LEFT -> enchantment.getMaxLevel();
            case SHIFT_RIGHT -> 0;
            case RIGHT -> level - 1;
            default -> level + 1;
        };
        held.set(ItemEdits.setEnchant(item, enchantment, Math.max(0, Math.min(MAX_LEVEL, next))));
        update();
    }

    @Override
    protected void setControls() {
        ItemStack item = held.get();
        if (item != null) {
            getInventory().setItem(getSize() - 6, item.clone());
        }
        getInventory().setItem(getSize() - 5, new ItemBuilder(Material.ARROW).name("&eBack").build());
    }

    @Override
    public void handleClick(InventoryClickEvent event) {
        if (event.getRawSlot() == getSize() - 5) {
            later(editor::reopen);
            return;
        }
        super.handleClick(event);
    }

    private void later(Runnable task) {
        editor.getPlugin().getServer().getScheduler().runTask(editor.getPlugin(), task);
    }
}
