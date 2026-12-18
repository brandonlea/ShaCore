package dev.sha256.shaCore.core.command.menu;

import dev.sha256.shaCore.ShaCore;
import dev.sha256.shaCore.command.BaseCommand;
import dev.sha256.shaCore.command.CommandContext;
import dev.sha256.shaCore.command.argument.Args;
import org.bukkit.entity.Player;

public class MenuOpenCommand extends BaseCommand {

    private final ShaCore plugin;

    public MenuOpenCommand(ShaCore plugin) {
        super("open");
        this.plugin = plugin;
        permission("shacore.admin.menu.open");
        description("Open a menu for yourself or a player");
        arg("name", MenuArgs.menu(plugin));
        optionalArg("player", Args.player());
    }

    @Override
    protected void execute(CommandContext context) {
        String name = context.get("name");
        Player target = context.getOrDefault("player", null);
        if (target == null) {
            if (!context.isPlayer()) {
                context.message("player-only");
                return;
            }
            target = context.player();
        }

        plugin.getMenuRegistry().open(name, target);
        if (target != context.sender()) {
            context.message("menu-opened", "menu", name, "player", target.getName());
        }
    }
}
