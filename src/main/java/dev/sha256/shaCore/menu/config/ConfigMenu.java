package dev.sha256.shaCore.menu.config;

import dev.sha256.shaCore.menu.Menu;
import dev.sha256.shaCore.menu.MenuRegistry;
import dev.sha256.shaCore.menu.event.MenuClickEvent;
import dev.sha256.shaCore.util.Placeholders;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.inventory.ItemStack;

import java.util.List;

public class ConfigMenu extends Menu {

    private final MenuRegistry registry;
    private final MenuConfig menuConfig;

    public ConfigMenu(MenuRegistry registry, MenuConfig menuConfig, Player player) {
        super(Placeholders.apply(player, menuConfig.getTitle()), menuConfig.getType(), menuConfig.getRows(), player);
        this.registry = registry;
        this.menuConfig = menuConfig;
    }

    @Override
    public String getMenuName() {
        return menuConfig.getName();
    }

    @Override
    protected void setItems() {
        for (MenuItem item : menuConfig.getItems().values()) {
            if (item.slot() < 0 || item.slot() >= getSize()) {
                continue;
            }

            ItemStack display;
            if (item.canUse(getPlayer())) {
                display = item.item();
            } else if (item.hideLocked()) {
                continue;
            } else {
                display = item.lockedItem() != null ? item.lockedItem() : registry.getLockedItem();
            }
            getInventory().setItem(item.slot(), Placeholders.apply(getPlayer(), display));
        }
    }

    @Override
    public void handleClick(InventoryClickEvent event) {
        int slot = event.getRawSlot();
        if (slot < 0 || slot >= getSize()) {
            return;
        }

        MenuItem item = menuConfig.getItems().get(slot);
        if (item == null) {
            return;
        }

        Player player = getPlayer();
        if (!item.canUse(player)) {
            if (!item.hideLocked()) {
                registry.getMessages().send(player, "menu-locked");
            }
            return;
        }

        MenuClickEvent clickEvent = new MenuClickEvent(player, this, menuConfig.getName(), slot, event.getClick(), event.getCurrentItem());
        Bukkit.getPluginManager().callEvent(clickEvent);
        if (clickEvent.isCancelled()) {
            return;
        }

        List<String> actions = item.actions().forClick(ClickKind.of(event.getClick()));
        if (actions.isEmpty() || !registry.checkCooldown(player, menuConfig, item)) {
            return;
        }
        registry.runActions(Placeholders.apply(player, actions), player, menuConfig.getName());
    }

    @Override
    public void handleDrag(InventoryDragEvent event) {
    }
}
