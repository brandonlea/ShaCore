package dev.sha256.shaCore.item;

import dev.sha256.shaCore.menu.GuiType;
import dev.sha256.shaCore.menu.Menu;
import dev.sha256.shaCore.message.Messages;
import dev.sha256.shaCore.util.ChatPrompt;
import dev.sha256.shaCore.util.ItemBuilder;
import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import java.util.function.UnaryOperator;

public class ItemEditorMenu extends Menu {

    private static final int PREVIEW = 4;
    private static final int NAME = 19;
    private static final int LORE = 20;
    private static final int ENCHANTS = 21;
    private static final int AMOUNT = 22;
    private static final int GLOW = 23;
    private static final int UNBREAKABLE = 24;
    private static final int FLAGS = 25;
    private static final int COPY = 39;
    private static final int CLOSE = 41;

    private final JavaPlugin plugin;
    private final ChatPrompt prompt;
    private final Messages messages;
    private final HeldItem held;

    public ItemEditorMenu(JavaPlugin plugin, ChatPrompt prompt, Messages messages, HeldItem held) {
        super(messages.raw("item-editor-title"), GuiType.CHEST, 5, held.player());
        this.plugin = plugin;
        this.prompt = prompt;
        this.messages = messages;
        this.held = held;
    }

    @Override
    protected void setItems() {
        ItemStack filler = new ItemBuilder(Material.GRAY_STAINED_GLASS_PANE).name(" ").build();
        for (int slot = 0; slot < getSize(); slot++) {
            getInventory().setItem(slot, filler);
        }

        ItemStack item = held.get();
        if (item == null) {
            return;
        }
        ItemMeta meta = item.getItemMeta();

        getInventory().setItem(PREVIEW, item.clone());
        getInventory().setItem(NAME, button(Material.NAME_TAG, "&eName",
                "&7Now: &f" + (meta.hasDisplayName() ? meta.getDisplayName() : "&8none"),
                "", "&aLeft-click &7to rename", "&cRight-click &7to reset"));
        getInventory().setItem(LORE, button(Material.WRITABLE_BOOK, "&eLore", loreLines(item)));
        getInventory().setItem(ENCHANTS, button(Material.ENCHANTED_BOOK, "&eEnchantments", enchantLines(meta)));
        getInventory().setItem(AMOUNT, button(Material.CHEST, "&eAmount",
                "&7Now: &f" + item.getAmount(), "",
                "&aLeft-click &7+1, &cright-click &7-1",
                "&aShift-left &7max, &cshift-right &71"));
        getInventory().setItem(GLOW, button(Material.GLOWSTONE_DUST, "&eGlow",
                state(ItemEdits.hasGlow(item)), "", "&7Click to toggle"));
        getInventory().setItem(UNBREAKABLE, button(Material.OBSIDIAN, "&eUnbreakable",
                state(meta.isUnbreakable()), "", "&7Click to toggle"));
        getInventory().setItem(FLAGS, button(Material.PAPER, "&eHide details",
                state(!meta.getItemFlags().isEmpty()), "&7Hides enchantments, attributes and more", "", "&7Click to toggle"));
        getInventory().setItem(COPY, button(Material.HOPPER, "&aGive a copy", "&7Puts a copy in your inventory"));
        getInventory().setItem(CLOSE, button(Material.BARRIER, "&cClose"));
    }

    @Override
    public void handleClick(InventoryClickEvent event) {
        int slot = event.getRawSlot();
        if (slot >= getSize()) {
            return;
        }
        if (slot == CLOSE) {
            later(() -> getPlayer().closeInventory());
            return;
        }

        ItemStack item = held.get();
        if (item == null) {
            messages.send(getPlayer(), "item-no-item");
            later(() -> getPlayer().closeInventory());
            return;
        }

        ClickType click = event.getClick();
        switch (slot) {
            case NAME -> {
                if (click.isRightClick()) {
                    apply(current -> ItemEdits.setName(current, null));
                } else {
                    ask("item-name-prompt", answer -> apply(current -> ItemEdits.setName(current, answer)));
                }
            }
            case LORE -> {
                if (click == ClickType.SHIFT_RIGHT) {
                    apply(current -> ItemEdits.setLore(current, List.of()));
                } else if (click.isRightClick()) {
                    List<String> lore = ItemEdits.getLore(item);
                    if (!lore.isEmpty()) {
                        apply(current -> ItemEdits.removeLoreLine(current, lore.size()));
                    }
                } else {
                    ask("item-lore-prompt", answer -> apply(current -> ItemEdits.addLore(current, answer)));
                }
            }
            case ENCHANTS -> later(() -> new EnchantmentMenu(this, held, messages).open());
            case AMOUNT -> apply(current -> ItemEdits.setAmount(current, switch (click) {
                case SHIFT_LEFT -> current.getMaxStackSize();
                case SHIFT_RIGHT -> 1;
                case RIGHT -> current.getAmount() - 1;
                default -> current.getAmount() + 1;
            }));
            case GLOW -> apply(ItemEdits::toggleGlow);
            case UNBREAKABLE -> apply(ItemEdits::toggleUnbreakable);
            case FLAGS -> apply(ItemEdits::toggleHideFlags);
            case COPY -> getPlayer().getInventory().addItem(item.clone()).values()
                    .forEach(left -> getPlayer().getWorld().dropItem(getPlayer().getLocation(), left));
            default -> {
            }
        }
    }

    @Override
    public void handleDrag(InventoryDragEvent event) {
    }

    void reopen() {
        new ItemEditorMenu(plugin, prompt, messages, held).open();
    }

    JavaPlugin getPlugin() {
        return plugin;
    }

    private void apply(UnaryOperator<ItemStack> change) {
        ItemStack item = held.get();
        if (item == null) {
            messages.send(getPlayer(), "item-no-item");
            return;
        }
        held.set(change.apply(item));
        update();
    }

    private void ask(String key, Consumer<String> onAnswer) {
        Player player = getPlayer();
        later(() -> {
            player.closeInventory();
            prompt.ask(player, messages.get(key), answer -> {
                onAnswer.accept(answer);
                reopen();
            }, this::reopen);
        });
    }

    private void later(Runnable task) {
        plugin.getServer().getScheduler().runTask(plugin, task);
    }

    private static List<String> loreLines(ItemStack item) {
        List<String> lines = new ArrayList<>();
        List<String> lore = ItemEdits.getLore(item);
        if (lore.isEmpty()) {
            lines.add("&8No lore");
        }
        for (int i = 0; i < lore.size(); i++) {
            lines.add("&7" + (i + 1) + ". &f" + lore.get(i));
        }
        lines.add("");
        lines.add("&aLeft-click &7to add a line");
        lines.add("&cRight-click &7to remove the last line");
        lines.add("&cShift-right-click &7to clear");
        return lines;
    }

    private static List<String> enchantLines(ItemMeta meta) {
        List<String> lines = new ArrayList<>();
        Map<Enchantment, Integer> enchants = meta.getEnchants();
        if (enchants.isEmpty()) {
            lines.add("&8None");
        }
        enchants.forEach((enchant, level) ->
                lines.add("&7" + ItemEdits.prettyName(ItemEdits.enchantmentId(enchant)) + " &f" + level));
        lines.add("");
        lines.add("&7Click to edit");
        return lines;
    }

    private static String state(boolean on) {
        return on ? "&7Now: &aon" : "&7Now: &coff";
    }

    private static ItemStack button(Material material, String name, String... lore) {
        return button(material, name, List.of(lore));
    }

    private static ItemStack button(Material material, String name, List<String> lore) {
        return new ItemBuilder(material).name(name).lore(lore).flags(ItemFlag.values()).build();
    }
}
