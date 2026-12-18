package dev.sha256.shaCore.core.command.menu;

import dev.sha256.shaCore.ShaCore;
import dev.sha256.shaCore.command.BaseCommand;
import dev.sha256.shaCore.command.CommandContext;

public class MenuDeleteCommand extends BaseCommand {

    private final ShaCore plugin;

    public MenuDeleteCommand(ShaCore plugin) {
        super("delete");
        this.plugin = plugin;
        permission("shacore.admin.menu.delete");
        description("Delete a menu and its file");
        arg("name", MenuArgs.menu(plugin));
    }

    @Override
    protected void execute(CommandContext context) {
        String name = context.get("name");
        plugin.getMenuRegistry().delete(name);
        context.message("menu-deleted", "menu", name);
    }
}
