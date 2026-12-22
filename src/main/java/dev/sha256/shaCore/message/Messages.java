package dev.sha256.shaCore.message;

import dev.sha256.shaCore.config.Config;
import dev.sha256.shaCore.util.ColorUtil;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.HashMap;
import java.util.Map;

public class Messages extends Config {

    private final Map<String, String> messages = new HashMap<>();

    public Messages(JavaPlugin plugin) {
        super(plugin, "messages.yml");
    }

    @Override
    protected void setDefaults() {
        FileConfiguration config = getConfig();
        config.addDefault("prefix", "&8[&a&lShaCore&8] &7");
        config.addDefault("no-permission", "&cYou don't have permission to do that.");
        config.addDefault("player-only", "&cOnly players can use this command.");
        config.addDefault("cooldown", "&cPlease wait &e{time}s &cbefore using this again.");
        config.addDefault("usage", "&cUsage: &7{usage}");
        config.addDefault("help-header", "&7Help for &a/{command}&7:");
        config.addDefault("help-line", "&a{usage} &8- &7{description}");
        config.addDefault("invalid-number", "&c'{input}' is not a valid number.");
        config.addDefault("number-too-small", "&cThe number must be at least {min}.");
        config.addDefault("number-too-large", "&cThe number must be at most {max}.");
        config.addDefault("invalid-boolean", "&c'{input}' must be true or false.");
        config.addDefault("player-not-found", "&cPlayer '{input}' is not online.");
        config.addDefault("world-not-found", "&cWorld '{input}' does not exist.");
        config.addDefault("invalid-choice", "&c'{input}' is not valid. Options: &7{choices}");
        config.addDefault("reloaded", "&aReloaded configs and modules.");
        config.addDefault("modules-header", "&7Loaded modules (&a{count}&7):");
        config.addDefault("modules-line", "&8- {status}{name} &7v{version}");
        config.addDefault("prompt-cancelled", "&7Cancelled.");
        config.addDefault("menu-created", "&aCreated menu &e{menu}&a.");
        config.addDefault("anvil-created", "&aCreated anvil menu &e{menu}&a.");
        config.addDefault("menu-exists", "&cA menu called &e{menu} &calready exists.");
        config.addDefault("menu-invalid-name", "&cMenu names can only use a-z, 0-9, - and _ (up to 32 characters).");
        config.addDefault("menu-saved", "&aSaved menu &e{menu}&a.");
        config.addDefault("menu-deleted", "&aDeleted menu &e{menu}&a.");
        config.addDefault("menu-title-set", "&aChanged the title of &e{menu}&a.");
        config.addDefault("menu-opened", "&aOpened &e{menu} &afor &e{player}&a.");
        config.addDefault("menu-command-set", "&a/{command} &anow opens &e{menu}&a.");
        config.addDefault("menu-command-removed", "&e{menu} &ano longer has a command.");
        config.addDefault("menu-command-invalid", "&cCommands can only use a-z, 0-9, - and _ (up to 32 characters).");
        config.addDefault("menu-command-used", "&c/{command} already opens &e{menu}&c.");
        config.addDefault("menu-command-taken", "&e/{command} &cis used by another plugin, so players need &e/{fallback}&c.");
        config.addDefault("menu-list", "&7Menus (&a{count}&7): &a{menus}");
        config.addDefault("menu-action-prompt", "&7Type the actions for slot &e{slot}&7, separated by &e; &7(now: &e{action}&7). Start one with &e[left]&7, &e[right]&7, &e[shift-left] &7or &e[shift-right] &7for a single click type. Type &enone &7to remove them or &ecancel &7to go back.");
        config.addDefault("menu-action-invalid", "&cUnknown click type &e{input}&c. Use left, right, shift-left or shift-right.");
        config.addDefault("menu-permission-prompt", "&7Type the permission needed for slot &e{slot} &7(now: &e{permission}&7). Type &enone &7to remove it or &ecancel &7to go back.");
        config.addDefault("menu-permission-set", "&aSlot &e{slot} &anow needs &e{permission}&a.");
        config.addDefault("menu-locked", "&cYou don't have permission to use that.");
        config.addDefault("menu-locked-item", "&cLocked");
        config.addDefault("menu-confirm-title", "&8Are you sure?");
        config.addDefault("not-enough-money", "&cYou need &e{price} &cbut only have &e{balance}&c.");
        config.addDefault("economy-disabled", "&cThe economy is not available right now.");
        config.addDefault("menu-editor-help", "&7Place items to build the menu. &eShift-right-click &7an item to set its actions, &eshift-left-click &7to set a permission. Close to save.");
        config.addDefault("anvil-editor-help", "&7Put items in the left and right slots, and click the result slot with an item to set the button. Type in the box to set the starting text. &eShift-right-click &7a slot to set the submit actions. Close to save.");
        config.addDefault("menu-action-set", "&aSlot &e{slot} &anow runs &e{action}&a.");
        config.addDefault("anvil-action-prompt", "&7Type the actions to run when the player submits, separated by &e; &7and using &e{input} &7for their text (now: &e{action}&7). Type &enone &7to remove them or &ecancel &7to stop.");
        config.addDefault("date-format", "dd/MM/yyyy");
        config.addDefault("player-no-data", "&cNo saved data for &e{player}&c.");
        config.addDefault("player-info-header", "&7Player &e{player} &7({status}&7)");
        config.addDefault("player-info-line", " &8- &7{key}: &f{value}");
        config.addDefault("item-no-item", "&cHold an item in your main hand first.");
        config.addDefault("item-updated", "&aItem updated.");
        config.addDefault("item-no-lore-line", "&cThat item has no lore line &e{line}&c.");
        config.addDefault("item-name-prompt", "&7Type the new name. Use &e& &7colour codes, or type &ecancel &7to go back.");
        config.addDefault("item-lore-prompt", "&7Type the lore line to add. Use &e& &7colour codes, or type &ecancel &7to go back.");
        config.addDefault("item-editor-title", "&8Item editor");
        config.addDefault("item-enchant-title", "&8Enchantments");
        config.addDefault("debug-header", "&7ShaCore &e{version} &7debug");
        config.addDefault("player-online", "&aonline");
        config.addDefault("player-offline", "&coffline");
        config.addDefault("anvil-action-set", "&a{menu} now runs &e{action} &aon submit.");
    }

    @Override
    protected void loadValues() {
        messages.clear();
        for (String key : getConfig().getKeys(false)) {
            messages.put(key, getConfig().getString(key, key));
        }
    }

    public String get(String key, Object... replacements) {
        return ColorUtil.color(messages.getOrDefault("prefix", "") + replace(key, replacements));
    }

    public String raw(String key, Object... replacements) {
        return ColorUtil.color(replace(key, replacements));
    }

    public void send(CommandSender sender, String key, Object... replacements) {
        sender.sendMessage(get(key, replacements));
    }

    private String replace(String key, Object... replacements) {
        String text = messages.getOrDefault(key, key);
        for (int i = 0; i + 1 < replacements.length; i += 2) {
            text = text.replace("{" + replacements[i] + "}", String.valueOf(replacements[i + 1]));
        }
        return text;
    }
}
