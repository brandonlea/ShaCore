package dev.sha256.shaCore.menu.editor;

import dev.sha256.shaCore.menu.anvil.AnvilInput;
import dev.sha256.shaCore.menu.anvil.AnvilSession;
import dev.sha256.shaCore.menu.anvil.AnvilSessions;
import dev.sha256.shaCore.menu.config.MenuConfig;
import dev.sha256.shaCore.menu.config.MenuItem;
import dev.sha256.shaCore.message.Messages;
import dev.sha256.shaCore.util.ChatPrompt;
import dev.sha256.shaCore.util.ColorUtil;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.event.inventory.PrepareAnvilEvent;
import org.bukkit.inventory.InventoryView;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.MenuType;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.view.AnvilView;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class AnvilEditor implements AnvilSession {

    private final JavaPlugin plugin;
    private final ChatPrompt prompt;
    private final Messages messages;
    private final MenuConfig config;
    private final Player player;
    private AnvilView view;
    private ItemStack result;
    private boolean prompting;
    private boolean done;

    AnvilEditor(JavaPlugin plugin, ChatPrompt prompt, Messages messages, MenuConfig config, Player player) {
        this.plugin = plugin;
        this.prompt = prompt;
        this.messages = messages;
        this.config = config;
        this.player = player;
    }

    void open() {
        view = MenuType.ANVIL.create(player, ColorUtil.color("&8Editing &0" + config.getName()));
        AnvilSessions.start(player, this);

        MenuItem left = config.getItems().get(AnvilInput.LEFT_SLOT);
        MenuItem right = config.getItems().get(AnvilInput.RIGHT_SLOT);
        MenuItem resultItem = config.getItems().get(AnvilInput.RESULT_SLOT);
        view.getTopInventory().setItem(AnvilInput.LEFT_SLOT,
                AnvilInput.leftItem(left == null ? null : left.item(), config.getText()));
        if (right != null) {
            view.getTopInventory().setItem(AnvilInput.RIGHT_SLOT, right.item().clone());
        }
        result = resultItem == null ? null : resultItem.item().clone();

        player.openInventory(view);
        messages.send(player, "anvil-editor-help");
    }

    @Override
    public boolean matches(InventoryView other) {
        return view != null && (other == view || other.getTopInventory().equals(view.getTopInventory()));
    }

    @Override
    public void prepare(PrepareAnvilEvent event) {
        event.setResult(result == null ? null : result.clone());
        event.getView().setRepairCost(0);
    }

    @Override
    public void click(InventoryClickEvent event) {
        int slot = event.getRawSlot();
        if (event.getClick() == ClickType.SHIFT_RIGHT && slot >= 0 && slot <= AnvilInput.RESULT_SLOT) {
            event.setCancelled(true);
            askActions();
            return;
        }
        if (slot != AnvilInput.RESULT_SLOT) {
            return;
        }

        event.setCancelled(true);
        ItemStack cursor = event.getCursor();
        result = cursor == null || cursor.getType().isAir() ? null : cursor.clone();
        Bukkit.getScheduler().runTask(plugin, () -> {
            if (!done) {
                view.getTopInventory().setItem(AnvilInput.RESULT_SLOT, result == null ? null : result.clone());
            }
        });
    }

    @Override
    public void drag(InventoryDragEvent event) {
        if (event.getRawSlots().contains(AnvilInput.RESULT_SLOT)) {
            event.setCancelled(true);
        }
    }

    @Override
    public void closed() {
        if (done) {
            return;
        }
        done = true;
        AnvilSessions.end(player, this);
        save();
        if (!prompting) {
            messages.send(player, "menu-saved", "menu", config.getName());
        }
    }

    @Override
    public void discard() {
        if (done) {
            return;
        }
        done = true;
        save();
    }

    private void askActions() {
        prompting = true;
        String current = describe(config.getSubmitActions());
        Bukkit.getScheduler().runTask(plugin, () -> {
            player.closeInventory();
            prompt.ask(player, messages.get("anvil-action-prompt", "action", current), answer -> {
                List<String> actions = MenuConfig.parseActions(answer);
                config.setSubmitActions(actions);
                config.save();
                messages.send(player, "anvil-action-set", "menu", config.getName(), "action", describe(actions));
                reopen();
            }, this::reopen);
        });
    }

    private void reopen() {
        new AnvilEditor(plugin, prompt, messages, config, player).open();
    }

    private void save() {
        Map<Integer, ItemStack> contents = new HashMap<>();
        ItemStack left = view.getTopInventory().getItem(AnvilInput.LEFT_SLOT);
        if (left != null && !left.getType().isAir()) {
            contents.put(AnvilInput.LEFT_SLOT, withoutText(left.clone(), config.getText()));
        }
        ItemStack right = view.getTopInventory().getItem(AnvilInput.RIGHT_SLOT);
        if (right != null && !right.getType().isAir()) {
            contents.put(AnvilInput.RIGHT_SLOT, right.clone());
        }
        if (result != null) {
            contents.put(AnvilInput.RESULT_SLOT, result.clone());
        }

        String renamed = view.getRenameText();
        if (renamed != null) {
            config.setText(renamed.trim());
        }
        config.setContents(contents);
        config.save();
        view.getTopInventory().clear();
    }

    private static ItemStack withoutText(ItemStack item, String text) {
        ItemMeta meta = item.getItemMeta();
        if (meta == null || !meta.hasDisplayName()) {
            return item;
        }
        String name = ColorUtil.strip(meta.getDisplayName()).trim();
        if (name.isEmpty() || name.equals(ColorUtil.strip(ColorUtil.color(text)).trim())) {
            meta.setDisplayName(null);
            item.setItemMeta(meta);
        }
        return item;
    }

    static String describe(List<String> actions) {
        return actions.isEmpty() ? "none" : String.join("; ", actions);
    }
}
