package dev.sha256.shaCore.menu.anvil;

import dev.sha256.shaCore.util.ColorUtil;
import dev.sha256.shaCore.util.ItemBuilder;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.PrepareAnvilEvent;
import org.bukkit.inventory.InventoryView;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.MenuType;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.view.AnvilView;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.function.Consumer;

public class AnvilInput implements AnvilSession {

    public static final int LEFT_SLOT = 0;
    public static final int RIGHT_SLOT = 1;
    public static final int RESULT_SLOT = 2;

    private final JavaPlugin plugin;
    private final Player player;
    private String title = "Enter text";
    private String text = "";
    private ItemStack left;
    private ItemStack right;
    private ItemStack result;
    private Consumer<String> onSubmit = input -> {
    };
    private Runnable onCancel = () -> {
    };
    private AnvilView view;
    private boolean finished;

    public AnvilInput(JavaPlugin plugin, Player player) {
        this.plugin = plugin;
        this.player = player;
    }

    public AnvilInput title(String title) {
        this.title = title;
        return this;
    }

    public AnvilInput text(String text) {
        this.text = text == null ? "" : text;
        return this;
    }

    public AnvilInput left(ItemStack item) {
        this.left = item;
        return this;
    }

    public AnvilInput right(ItemStack item) {
        this.right = item;
        return this;
    }

    public AnvilInput result(ItemStack item) {
        this.result = item;
        return this;
    }

    public AnvilInput onSubmit(Consumer<String> onSubmit) {
        this.onSubmit = onSubmit;
        return this;
    }

    public AnvilInput onCancel(Runnable onCancel) {
        this.onCancel = onCancel;
        return this;
    }

    public void open() {
        view = MenuType.ANVIL.create(player, ColorUtil.color(title));
        AnvilSessions.start(player, this);
        view.getTopInventory().setItem(LEFT_SLOT, leftItem(left, text));
        if (right != null) {
            view.getTopInventory().setItem(RIGHT_SLOT, right.clone());
        }
        player.openInventory(view);
    }

    public static ItemStack leftItem(ItemStack base, String text) {
        ItemStack item = base == null ? new ItemStack(Material.PAPER) : base.clone();
        ItemMeta meta = item.getItemMeta();
        if (meta != null && (!text.isEmpty() || !meta.hasDisplayName())) {
            meta.setDisplayName(text.isEmpty() ? " " : text);
            item.setItemMeta(meta);
        }
        return item;
    }

    public static ItemStack resultItem(ItemStack base, String input) {
        if (base == null) {
            return new ItemBuilder(Material.PAPER).name(input.isEmpty() ? " " : input).build();
        }
        ItemStack item = base.clone();
        ItemMeta meta = item.getItemMeta();
        if (meta == null) {
            return item;
        }
        if (!meta.hasDisplayName()) {
            meta.setDisplayName(input.isEmpty() ? " " : input);
        } else {
            meta.setDisplayName(meta.getDisplayName().replace("{input}", input));
        }
        if (meta.hasLore()) {
            meta.setLore(meta.getLore().stream().map(line -> line.replace("{input}", input)).toList());
        }
        item.setItemMeta(meta);
        return item;
    }

    @Override
    public boolean matches(InventoryView other) {
        return view != null && (other == view || other.getTopInventory().equals(view.getTopInventory()));
    }

    @Override
    public void prepare(PrepareAnvilEvent event) {
        event.setResult(resultItem(result, currentText()));
        event.getView().setRepairCost(0);
    }

    @Override
    public void click(InventoryClickEvent event) {
        event.setCancelled(true);
        if (event.getRawSlot() == RESULT_SLOT) {
            submit();
        }
    }

    @Override
    public void closed() {
        AnvilSessions.end(player, this);
        view.getTopInventory().clear();
        if (finished) {
            return;
        }
        finished = true;
        Bukkit.getScheduler().runTask(plugin, onCancel);
    }

    @Override
    public void discard() {
        finished = true;
        if (view != null) {
            view.getTopInventory().clear();
        }
    }

    private void submit() {
        if (finished) {
            return;
        }
        finished = true;
        String input = currentText();
        AnvilSessions.end(player, this);
        view.getTopInventory().clear();
        Bukkit.getScheduler().runTask(plugin, () -> {
            player.closeInventory();
            onSubmit.accept(input);
        });
    }

    private String currentText() {
        String renamed = view.getRenameText();
        String input = renamed == null || renamed.isBlank() ? text : renamed;
        return ColorUtil.strip(input).trim();
    }
}
