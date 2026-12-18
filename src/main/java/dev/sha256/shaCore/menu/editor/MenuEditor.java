package dev.sha256.shaCore.menu.editor;

import dev.sha256.shaCore.menu.GuiType;
import dev.sha256.shaCore.menu.Menu;
import dev.sha256.shaCore.menu.config.ClickActions;
import dev.sha256.shaCore.menu.config.MenuConfig;
import dev.sha256.shaCore.menu.config.MenuItem;
import dev.sha256.shaCore.message.Messages;
import dev.sha256.shaCore.util.ChatPrompt;
import dev.sha256.shaCore.util.ColorUtil;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Consumer;

public class MenuEditor extends Menu {

    private final JavaPlugin plugin;
    private final ChatPrompt prompt;
    private final Messages messages;
    private final MenuConfig config;
    private boolean prompting;

    private MenuEditor(JavaPlugin plugin, ChatPrompt prompt, Messages messages, MenuConfig config, Player player) {
        super(ColorUtil.color("&8Editing &0" + config.getName()), config.getType(), config.getRows(), player);
        this.plugin = plugin;
        this.prompt = prompt;
        this.messages = messages;
        this.config = config;
    }

    public static void edit(JavaPlugin plugin, ChatPrompt prompt, Messages messages, MenuConfig config, Player player) {
        if (config.getType() == GuiType.ANVIL) {
            new AnvilEditor(plugin, prompt, messages, config, player).open();
            return;
        }
        new MenuEditor(plugin, prompt, messages, config, player).open();
        messages.send(player, "menu-editor-help");
    }

    @Override
    protected void setItems() {
        for (MenuItem item : config.getItems().values()) {
            if (item.slot() >= 0 && item.slot() < getSize()) {
                getInventory().setItem(item.slot(), item.item().clone());
            }
        }
    }

    @Override
    public boolean cancelClicks() {
        return false;
    }

    @Override
    public void handleClick(InventoryClickEvent event) {
        int slot = event.getRawSlot();
        ClickType click = event.getClick();
        if (slot < 0 || slot >= getSize() || (click != ClickType.SHIFT_RIGHT && click != ClickType.SHIFT_LEFT)) {
            return;
        }
        event.setCancelled(true);

        ItemStack item = getInventory().getItem(slot);
        if (item == null || item.getType().isAir()) {
            return;
        }

        prompting = true;
        saveContents();
        if (click == ClickType.SHIFT_RIGHT) {
            askActions(slot);
        } else {
            askPermission(slot);
        }
    }

    private void askActions(int slot) {
        String current = config.getClickActions(slot).format();
        ask(messages.get("menu-action-prompt", "slot", slot, "action", current), answer -> {
            ClickActions actions;
            try {
                actions = ClickActions.parse(answer);
            } catch (IllegalArgumentException e) {
                messages.send(getPlayer(), "menu-action-invalid", "input", e.getMessage());
                return;
            }
            config.setClickActions(slot, actions);
            config.save();
            messages.send(getPlayer(), "menu-action-set", "slot", slot, "action", actions.format());
        });
    }

    private void askPermission(int slot) {
        MenuItem item = config.getItems().get(slot);
        String current = item == null || item.permission() == null ? "none" : item.permission();
        ask(messages.get("menu-permission-prompt", "slot", slot, "permission", current), answer -> {
            String permission = answer.equalsIgnoreCase("none") ? "" : answer.trim();
            config.setPermission(slot, permission);
            config.save();
            messages.send(getPlayer(), "menu-permission-set", "slot", slot,
                    "permission", permission.isEmpty() ? "none" : permission);
        });
    }

    private void ask(String message, Consumer<String> onAnswer) {
        Player player = getPlayer();
        Bukkit.getScheduler().runTask(plugin, () -> {
            player.closeInventory();
            prompt.ask(player, message, answer -> {
                onAnswer.accept(answer);
                reopen();
            }, this::reopen);
        });
    }

    @Override
    public void handleDrag(InventoryDragEvent event) {
    }

    @Override
    public void onClose(InventoryCloseEvent event) {
        saveContents();
        if (!prompting) {
            messages.send(getPlayer(), "menu-saved", "menu", config.getName());
        }
    }

    private void reopen() {
        new MenuEditor(plugin, prompt, messages, config, getPlayer()).open();
    }

    private void saveContents() {
        Map<Integer, ItemStack> contents = new HashMap<>();
        for (int slot = 0; slot < getSize(); slot++) {
            ItemStack item = getInventory().getItem(slot);
            if (item != null && !item.getType().isAir()) {
                contents.put(slot, item);
            }
        }
        config.setContents(contents);
        config.save();
    }
}
