package dev.sha256.shaCore.core.command.menu;

import dev.sha256.shaCore.ShaCore;
import dev.sha256.shaCore.command.BaseCommand;
import dev.sha256.shaCore.command.CommandContext;

import java.util.Set;

public class MenuListCommand extends BaseCommand {

    private final ShaCore plugin;

    public MenuListCommand(ShaCore plugin) {
        super("list");
        this.plugin = plugin;
        permission("shacore.admin.menu");
        description("List every menu");
    }

    @Override
    protected void execute(CommandContext context) {
        Set<String> names = plugin.getMenuRegistry().getNames();
        context.message("menu-list", "count", names.size(), "menus", names.isEmpty() ? "none" : String.join(", ", names));
    }
}
