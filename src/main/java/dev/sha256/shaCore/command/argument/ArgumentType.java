package dev.sha256.shaCore.command.argument;

import org.bukkit.command.CommandSender;

import java.util.List;

public interface ArgumentType<T> {

    T parse(CommandSender sender, String input) throws ArgumentException;

    default List<String> suggest(CommandSender sender) {
        return List.of();
    }

    default boolean greedy() {
        return false;
    }
}
