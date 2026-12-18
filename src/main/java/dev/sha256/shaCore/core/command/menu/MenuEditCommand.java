package dev.sha256.shaCore.core.command.menu;

import dev.sha256.shaCore.ShaCore;
import dev.sha256.shaCore.command.BaseCommand;
import dev.sha256.shaCore.command.CommandContext;
import dev.sha256.shaCore.menu.editor.MenuEditor;

public class MenuEditCommand extends BaseCommand {

    private final ShaCore plugin;

    public MenuEditCommand(ShaCore plugin) {
        super("edit");
        this.plugin = plugin;
        permission("shacore.admin.menu.edit");
        description("Open the editor for a menu");
        playerOnly();
        arg("name", MenuArgs.menu(plugin));
    }

    @Override
    protected void execute(CommandContext context) {
        MenuEditor.edit(plugin, plugin.getChatPrompt(), plugin.getMessages(),
                plugin.getMenuRegistry().get(context.get("name")), context.player());
    }
}
