package dev.sha256.shaCore.core.command.menu;

import dev.sha256.shaCore.ShaCore;
import dev.sha256.shaCore.command.BaseCommand;
import dev.sha256.shaCore.command.CommandContext;
import dev.sha256.shaCore.command.argument.Args;
import dev.sha256.shaCore.menu.MenuRegistry;
import dev.sha256.shaCore.menu.config.MenuCommandNames;
import dev.sha256.shaCore.menu.config.MenuConfig;

import java.util.Locale;

public class MenuSetCommandCommand extends BaseCommand {

    private final ShaCore plugin;

    public MenuSetCommandCommand(ShaCore plugin) {
        super("command");
        this.plugin = plugin;
        aliases("cmd");
        permission("shacore.admin.menu.edit");
        description("Set the command that opens a menu");
        arg("name", MenuArgs.menu(plugin));
        arg("command", Args.word());
    }

    @Override
    protected void execute(CommandContext context) {
        MenuRegistry registry = plugin.getMenuRegistry();
        MenuConfig config = registry.get(context.get("name"));
        String input = context.get("command");

        if (MenuCommandNames.isNone(input)) {
            config.setCommand(null);
            config.save();
            registry.syncCommands();
            context.message("menu-command-removed", "menu", config.getName());
            return;
        }

        String command = MenuCommandNames.normalize(input);
        if (command == null) {
            context.message("menu-command-invalid");
            return;
        }

        String owner = registry.commandOwner(command);
        if (owner != null && !owner.equals(config.getName())) {
            context.message("menu-command-used", "command", command, "menu", owner);
            return;
        }

        config.setCommand(command);
        config.save();
        registry.syncCommands();
        context.message("menu-command-set", "menu", config.getName(), "command", command);
        if (!registry.ownsCommand(config.getName())) {
            context.message("menu-command-taken", "command", command,
                    "fallback", plugin.getName().toLowerCase(Locale.ROOT) + ":" + command);
        }
    }
}
