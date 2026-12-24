package dev.sha256.shaCore.region;

import dev.sha256.shaCore.menu.ConfirmMenu;
import dev.sha256.shaCore.menu.GuiType;
import dev.sha256.shaCore.menu.Menu;
import dev.sha256.shaCore.menu.config.MenuConfig;
import dev.sha256.shaCore.message.Messages;
import dev.sha256.shaCore.util.ChatPrompt;
import dev.sha256.shaCore.util.Durations;
import dev.sha256.shaCore.util.ItemBuilder;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

public class RegionEditorMenu extends Menu {

    private static final int INFO = 4;
    private static final int ENTER = 19;
    private static final int LEAVE = 20;
    private static final int COOLDOWN = 21;
    private static final int REDEFINE = 22;
    private static final int COLOR = 23;
    private static final int OUTLINE = 24;
    private static final int SHOW = 25;
    private static final int BACK = 39;
    private static final int CLOSE = 40;
    private static final int DELETE = 41;
    private static final int SHOW_SECONDS = 30;

    private final JavaPlugin plugin;
    private final ChatPrompt prompt;
    private final Messages messages;
    private final RegionManager regions;
    private final String name;

    public RegionEditorMenu(JavaPlugin plugin, ChatPrompt prompt, Messages messages, RegionManager regions,
                            String name, Player player) {
        super(messages.raw("region-editor-title", "region", name), GuiType.CHEST, 5, player);
        this.plugin = plugin;
        this.prompt = prompt;
        this.messages = messages;
        this.regions = regions;
        this.name = name;
    }

    @Override
    protected void setItems() {
        ItemStack filler = new ItemBuilder(Material.GRAY_STAINED_GLASS_PANE).name(" ").hideTooltip().build();
        for (int slot = 0; slot < getSize(); slot++) {
            getInventory().setItem(slot, filler);
        }

        Region region = regions.get(name).orElse(null);
        if (region == null) {
            return;
        }

        getInventory().setItem(INFO, icon(region));
        getInventory().setItem(ENTER, button(Material.LIME_CONCRETE, "&eWhen players enter", actionLines(RegionTrigger.ENTER)));
        getInventory().setItem(LEAVE, button(Material.RED_CONCRETE, "&eWhen players leave", actionLines(RegionTrigger.LEAVE)));
        getInventory().setItem(COOLDOWN, button(Material.CLOCK, "&eCooldown",
                "&7Now: &f" + Durations.format(regions.getCooldown(name)),
                "&7How long before the actions can",
                "&7run again for the same player",
                "", "&aLeft-click &7to change", "&cRight-click &7to remove"));

        String selection = regions.getSelections().get(getPlayer(), name).map(Region::size).orElse(null);
        getInventory().setItem(REDEFINE, button(Material.BLAZE_ROD, "&eRedefine area",
                selection == null ? "&cSelect two corners with &f/sc region wand" : "&7Your selection: &f" + selection,
                "&7Its actions and settings are kept",
                "", "&aLeft-click &7to use your selection", "&aRight-click &7to also cover every height"));

        String hex = regions.getColor(name);
        RegionColor color = RegionColor.of(hex);
        getInventory().setItem(COLOR, button(color == null ? Material.GRAY_DYE : color.icon(), "&eOutline colour",
                "&7Now: &f" + (hex == null ? "&7from config.yml" : color == null ? hex : color.label()),
                "", "&aLeft-click &7for the next colour", "&cRight-click &7to use config.yml's"));
        getInventory().setItem(OUTLINE, button(Material.ENDER_EYE, "&eShow outline on enter",
                regions.isOutlineShown(name) ? "&aOn" : "&cOff", "", "&7Click to toggle"));
        getInventory().setItem(SHOW, button(Material.SPYGLASS, "&eShow me the outline", "&7Closes this menu"));

        getInventory().setItem(BACK, button(Material.ARROW, "&eAll regions"));
        getInventory().setItem(CLOSE, button(Material.BARRIER, "&cClose"));
        getInventory().setItem(DELETE, button(Material.TNT, "&cDelete region"));
    }

    static ItemStack icon(Region region) {
        return button(Material.GRASS_BLOCK, "&a" + region.name(),
                "&7World: &f" + region.world(),
                "&7Size: &f" + region.size(),
                "&7From: &f" + region.minX() + ", " + region.minY() + ", " + region.minZ(),
                "&7To: &f" + region.maxX() + ", " + region.maxY() + ", " + region.maxZ());
    }

    @Override
    public void handleClick(InventoryClickEvent event) {
        Region region = regions.get(name).orElse(null);
        int slot = event.getRawSlot();
        if (region == null || slot == CLOSE) {
            later(() -> getPlayer().closeInventory());
            return;
        }

        boolean right = event.getClick().isRightClick();
        switch (slot) {
            case ENTER -> editActions(RegionTrigger.ENTER, right);
            case LEAVE -> editActions(RegionTrigger.LEAVE, right);
            case COOLDOWN -> {
                if (right) {
                    regions.setCooldown(name, 0);
                    update();
                } else {
                    ask(messages.get("region-cooldown-prompt"), this::setCooldown);
                }
            }
            case REDEFINE -> redefine(right);
            case COLOR -> {
                regions.setColor(name, right ? null : RegionColor.after(regions.getColor(name)).hex());
                update();
            }
            case OUTLINE -> {
                regions.setOutlineShown(name, !regions.isOutlineShown(name));
                update();
            }
            case SHOW -> {
                regions.show(getPlayer(), region, SHOW_SECONDS);
                later(() -> getPlayer().closeInventory());
            }
            case BACK -> later(() -> new RegionListMenu(plugin, prompt, messages, regions, getPlayer()).open());
            case DELETE -> later(() -> confirmDelete(region));
            default -> {
            }
        }
    }

    @Override
    public void handleDrag(InventoryDragEvent event) {
    }

    private void editActions(RegionTrigger trigger, boolean remove) {
        if (remove) {
            regions.setActions(name, trigger, List.of());
            update();
            return;
        }
        List<String> now = regions.getActions(name, trigger);
        ask(messages.get("region-actions-prompt", "trigger", trigger.key(),
                "actions", now.isEmpty() ? "none" : String.join("; ", now)),
                answer -> regions.setActions(name, trigger, MenuConfig.parseActions(answer)));
    }

    private void redefine(boolean full) {
        Region region = regions.redefine(getPlayer(), name, full).orElse(null);
        if (region == null) {
            messages.send(getPlayer(), "region-no-selection");
        } else {
            regions.show(getPlayer(), region, SHOW_SECONDS);
            messages.send(getPlayer(), "region-redefined", "region", name, "size", region.size());
        }
        later(() -> getPlayer().closeInventory());
    }

    private void setCooldown(String answer) {
        long seconds = Durations.parseSeconds(answer);
        if (seconds < 0) {
            messages.send(getPlayer(), "region-cooldown-invalid", "input", answer);
            return;
        }
        regions.setCooldown(name, seconds);
    }

    private void confirmDelete(Region region) {
        new ConfirmMenu(plugin, messages.raw("region-delete-title", "region", name), getPlayer())
                .info(icon(region))
                .onConfirm(() -> {
                    regions.delete(name);
                    messages.send(getPlayer(), "region-deleted", "region", name);
                })
                .onCancel(this::reopen)
                .open();
    }

    private void reopen() {
        if (getPlayer().isOnline()) {
            new RegionEditorMenu(plugin, prompt, messages, regions, name, getPlayer()).open();
        }
    }

    private void ask(String message, Consumer<String> onAnswer) {
        later(() -> {
            getPlayer().closeInventory();
            prompt.ask(getPlayer(), message, answer -> {
                onAnswer.accept(answer);
                reopen();
            }, this::reopen);
        });
    }

    private void later(Runnable task) {
        Bukkit.getScheduler().runTask(plugin, task);
    }

    private String[] actionLines(RegionTrigger trigger) {
        List<String> lines = new ArrayList<>();
        List<String> actions = regions.getActions(name, trigger);
        if (actions.isEmpty()) {
            lines.add("&8Nothing happens");
        }
        actions.forEach(action -> lines.add("&7- &f" + action));
        lines.add("");
        lines.add("&aLeft-click &7to change");
        lines.add("&cRight-click &7to remove");
        return lines.toArray(String[]::new);
    }

    private static ItemStack button(Material material, String name, String... lore) {
        return new ItemBuilder(material).name(name).lore(lore).build();
    }
}
