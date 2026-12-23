package dev.sha256.shaCore.core.command.menu;

import dev.sha256.shaCore.ShaCore;
import dev.sha256.shaCore.command.BaseCommand;

public class MenuCommand extends BaseCommand {

    public MenuCommand(ShaCore plugin) {
        super("menu");
        aliases("menus", "gui");
        permission("shacore.admin.menu");
        description("Create and edit menus");
        sub(new MenuCreateCommand(plugin));
        sub(new MenuEditCommand(plugin));
        sub(new MenuOpenCommand(plugin));
        sub(new MenuTitleCommand(plugin));
        sub(new MenuSetCommandCommand(plugin));
        sub(new MenuRequireCommand(plugin));
        sub(new MenuDeleteCommand(plugin));
        sub(new MenuListCommand(plugin));
    }
}
