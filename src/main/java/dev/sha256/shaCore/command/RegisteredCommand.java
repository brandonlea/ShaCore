package dev.sha256.shaCore.command;

import dev.sha256.shaCore.message.Messages;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

final class RegisteredCommand extends Command {

    private final BaseCommand command;
    private final Messages messages;

    RegisteredCommand(BaseCommand command, Messages messages) {
        super(command.getName(), command.getDescription(), "/" + command.getName(), new ArrayList<>(command.getAliases()));
        this.command = command;
        this.messages = messages;
        setPermission(command.getPermission());
    }

    @Override
    public boolean execute(CommandSender sender, String label, String[] args) {
        command.handle(sender, label.toLowerCase(Locale.ROOT), args, messages);
        return true;
    }

    @Override
    public List<String> tabComplete(CommandSender sender, String alias, String[] args) {
        return command.tabComplete(sender, args);
    }
}
