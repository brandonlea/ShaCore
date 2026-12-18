package dev.sha256.shaCore.core.command.menu;

import dev.sha256.shaCore.ShaCore;
import dev.sha256.shaCore.command.BaseCommand;
import dev.sha256.shaCore.command.CommandContext;
import dev.sha256.shaCore.command.argument.Args;
import dev.sha256.shaCore.menu.GuiType;
import dev.sha256.shaCore.menu.MenuRegistry;
import dev.sha256.shaCore.menu.config.MenuConfig;
import dev.sha256.shaCore.menu.editor.MenuEditor;

import java.util.Locale;
import java.util.regex.Pattern;

public class MenuCreateCommand extends BaseCommand {

    private static final Pattern VALID_NAME = Pattern.compile("[a-z0-9_-]{1,32}");

    private final ShaCore plugin;

    public MenuCreateCommand(ShaCore plugin) {
        super("create");
        this.plugin = plugin;
        permission("shacore.admin.menu.create");
        description("Create a menu and open the editor");
        playerOnly();
        arg("name", Args.word());
        arg("type", Args.enumOf(GuiType.class));
        optionalArg("rows", Args.integer(1, 6));
    }

    @Override
    protected void execute(CommandContext context) {
        String name = context.<String>get("name").toLowerCase(Locale.ROOT);
        if (!VALID_NAME.matcher(name).matches()) {
            context.message("menu-invalid-name");
            return;
        }

        MenuRegistry registry = plugin.getMenuRegistry();
        if (registry.exists(name)) {
            context.message("menu-exists", "menu", name);
            return;
        }

        GuiType type = context.get("type");
        int rows = context.getOrDefault("rows", 3);
        MenuConfig config = registry.create(name, type, rows);

        context.message(type == GuiType.ANVIL ? "anvil-created" : "menu-created", "menu", name);
        MenuEditor.edit(plugin, plugin.getChatPrompt(), plugin.getMessages(), config, context.player());
    }
}
