package dev.sha256.shaCore.menu.config;

import dev.sha256.shaCore.menu.Menu;
import dev.sha256.shaCore.menu.MenuRegistry;
import dev.sha256.shaCore.menu.event.MenuClickEvent;
import dev.sha256.shaCore.menu.requirement.RequirementChecker;
import dev.sha256.shaCore.util.Placeholders;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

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
            if (item.lockedItem() != null && registry.getRequirements().isMissingAny(getPlayer(), item.requirements())) {
                display = item.lockedItem();
            }
            getInventory().setItem(item.slot(), withRequirements(Placeholders.apply(getPlayer(), display), item));
        }
    }

    private ItemStack withRequirements(ItemStack display, MenuItem item) {
        ItemMeta meta = display.getItemMeta();
        if (meta == null || !meta.hasLore()) {
            return display;
        }
        meta.setLore(RequirementChecker.expand(meta.getLore(),
                registry.getRequirements().describe(getPlayer(), item.requirements())));
        display.setItemMeta(meta);
        return display;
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
        if (actions.isEmpty()) {
            return;
        }

        RequirementChecker.Passed passed = registry.getRequirements()
                .check(player, menuConfig.getName(), item.requirements(), !item.denyActions().isEmpty())
                .orElse(null);
        if (passed == null) {
            deny(item, actions);
            return;
        }
        if (!registry.checkCooldown(player, menuConfig, item)) {
            return;
        }
        if (!passed.take()) {
            deny(item, actions);
            return;
        }
        run(item, actions, actions);
    }

    private void deny(MenuItem item, List<String> actions) {
        run(item, actions, item.denyActions());
    }

    private void run(MenuItem item, List<String> clicked, List<String> toRun) {
        double price = ItemPlaceholders.price(item.requirements(), clicked, text -> Placeholders.apply(getPlayer(), text));
        ItemPlaceholders placeholders = new ItemPlaceholders(ItemPlaceholders.nameOf(item.item()),
                item.item().getAmount(), registry.getEconomy().format(price));
        registry.runActions(Placeholders.apply(getPlayer(), placeholders.apply(toRun)), getPlayer(), menuConfig.getName());
    }

    @Override
    public void handleDrag(InventoryDragEvent event) {
    }
}
