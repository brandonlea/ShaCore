package dev.sha256.shaCore.message;

import dev.sha256.shaCore.config.Config;
import dev.sha256.shaCore.util.ColorUtil;
import org.bukkit.command.CommandSender;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.HashMap;
import java.util.Map;

public class Messages extends Config {

    private final Map<String, String> messages = new HashMap<>();

    public Messages(JavaPlugin plugin) {
        super(plugin, "messages.yml");
    }

    @Override
    protected boolean useDefaultsFromJar() {
        return true;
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
        return MessageFile.fill(messages.getOrDefault(key, key), replacements);
    }
}
