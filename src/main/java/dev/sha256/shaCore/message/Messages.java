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
