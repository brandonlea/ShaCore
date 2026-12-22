package dev.sha256.shaCore.message;

import dev.sha256.shaCore.config.IConfig;
import dev.sha256.shaCore.util.ColorUtil;
import org.bukkit.command.CommandSender;

import java.util.List;

public class MessageFile {

    private final IConfig config;
    private final String section;

    public MessageFile(IConfig config) {
        this(config, "messages");
    }

    public MessageFile(IConfig config, String section) {
        this.config = config;
        this.section = section == null || section.isEmpty() ? "" : section + ".";
    }

    public static String fill(String text, Object... replacements) {
        String result = text;
        for (int i = 0; i + 1 < replacements.length; i += 2) {
            result = result.replace("{" + replacements[i] + "}", String.valueOf(replacements[i + 1]));
        }
        return result;
    }

    public String text(String path, Object... replacements) {
        return ColorUtil.color(fill(config.getConfig().getString(path, path), replacements));
    }

    public List<String> lines(String path, Object... replacements) {
        return config.getConfig().getStringList(path).stream()
                .map(line -> ColorUtil.color(fill(line, replacements)))
                .toList();
    }

    public String message(String key, Object... replacements) {
        return text(section + key, replacements);
    }

    public String prefix() {
        return ColorUtil.color(config.getConfig().getString(section + "prefix", ""));
    }

    public String prefixed(String key, Object... replacements) {
        return prefix() + message(key, replacements);
    }

    public void send(CommandSender sender, String key, Object... replacements) {
        sender.sendMessage(prefixed(key, replacements));
    }
}
