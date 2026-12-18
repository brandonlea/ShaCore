package dev.sha256.shaCore.core.command.menu;

import dev.sha256.shaCore.ShaCore;
import dev.sha256.shaCore.command.BaseCommand;
import dev.sha256.shaCore.command.CommandContext;
import dev.sha256.shaCore.command.argument.Args;
import dev.sha256.shaCore.menu.config.MenuConfig;

public class MenuTitleCommand extends BaseCommand {

    private final ShaCore plugin;

    public MenuTitleCommand(ShaCore plugin) {
        super("title");
        this.plugin = plugin;
        permission("shacore.admin.menu.edit");
        description("Change a menu's title");
        arg("name", MenuArgs.menu(plugin));
        arg("title", Args.text());
    }

    @Override
    protected void execute(CommandContext context) {
        MenuConfig config = plugin.getMenuRegistry().get(context.get("name"));
        config.setTitle(context.get("title"));
        config.save();
        context.message("menu-title-set", "menu", config.getName());
    }
}
