package dev.sha256.shaCore.command;

import dev.sha256.shaCore.message.Messages;
import dev.sha256.shaCore.util.ColorUtil;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.Map;

public final class CommandContext {

    private final CommandSender sender;
    private final String label;
    private final Map<String, Object> arguments;
    private final Messages messages;

    CommandContext(CommandSender sender, String label, Map<String, Object> arguments, Messages messages) {
        this.sender = sender;
        this.label = label;
        this.arguments = arguments;
        this.messages = messages;
    }

    public CommandSender sender() {
        return sender;
    }

    public boolean isPlayer() {
        return sender instanceof Player;
    }

    public Player player() {
        if (!(sender instanceof Player player)) {
            throw new IllegalStateException("Sender is not a player, mark the command with playerOnly()");
        }
        return player;
    }

    public String label() {
        return label;
    }

    @SuppressWarnings("unchecked")
    public <T> T get(String name) {
        return (T) arguments.get(name);
    }

    @SuppressWarnings("unchecked")
    public <T> T getOrDefault(String name, T fallback) {
        Object value = arguments.get(name);
        return value == null ? fallback : (T) value;
    }

    public boolean has(String name) {
        return arguments.containsKey(name);
    }

    public void reply(String text) {
        sender.sendMessage(ColorUtil.color(text));
    }

    public void message(String key, Object... replacements) {
        messages.send(sender, key, replacements);
    }

    public Messages messages() {
        return messages;
    }
}
