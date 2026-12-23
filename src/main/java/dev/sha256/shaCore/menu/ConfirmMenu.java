package dev.sha256.shaCore.menu;

import dev.sha256.shaCore.util.ItemBuilder;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;

public class ConfirmMenu extends Menu {

    public static final int CONFIRM_SLOT = 11;
    public static final int INFO_SLOT = 13;
    public static final int CANCEL_SLOT = 15;

    private final JavaPlugin plugin;
    private ItemStack info;
    private ItemStack confirmItem = new ItemBuilder(Material.LIME_CONCRETE).name("&aConfirm").build();
    private ItemStack cancelItem = new ItemBuilder(Material.RED_CONCRETE).name("&cCancel").build();
    private Runnable onConfirm = () -> {
    };
    private Runnable onCancel = () -> {
    };
    private boolean answered;

    public ConfirmMenu(JavaPlugin plugin, String title, Player player) {
        super(title, GuiType.CHEST, 3, player);
        this.plugin = plugin;
    }

    public ConfirmMenu info(ItemStack info) {
        this.info = info;
        return this;
    }

    public ConfirmMenu confirmItem(ItemStack item) {
        this.confirmItem = item;
        return this;
    }

    public ConfirmMenu cancelItem(ItemStack item) {
        this.cancelItem = item;
        return this;
    }

    public ConfirmMenu onConfirm(Runnable onConfirm) {
        this.onConfirm = onConfirm;
        return this;
    }

    public ConfirmMenu onCancel(Runnable onCancel) {
        this.onCancel = onCancel;
        return this;
    }

    @Override
    protected void setItems() {
        ItemStack filler = new ItemBuilder(Material.BLACK_STAINED_GLASS_PANE).name(" ").hideTooltip().build();
        for (int slot = 0; slot < getInventory().getSize(); slot++) {
            getInventory().setItem(slot, filler);
        }
        getInventory().setItem(CONFIRM_SLOT, confirmItem);
        getInventory().setItem(CANCEL_SLOT, cancelItem);
        if (info != null) {
            getInventory().setItem(INFO_SLOT, info);
        }
    }

    @Override
    public void handleClick(InventoryClickEvent event) {
        int slot = event.getRawSlot();
        if (slot == CONFIRM_SLOT) {
            answer(onConfirm);
        } else if (slot == CANCEL_SLOT) {
            answer(onCancel);
        }
    }

    @Override
    public void handleDrag(InventoryDragEvent event) {
    }

    @Override
    public void onClose(InventoryCloseEvent event) {
        if (!answered) {
            answered = true;
            plugin.getServer().getScheduler().runTask(plugin, onCancel);
        }
    }

    private void answer(Runnable callback) {
        if (answered) {
            return;
        }
        answered = true;
        plugin.getServer().getScheduler().runTask(plugin, () -> {
            getPlayer().closeInventory();
            callback.run();
        });
    }
}
