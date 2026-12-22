package dev.sha256.shaCore.menu;

import dev.sha256.shaCore.command.BaseCommand;
import dev.sha256.shaCore.command.CommandContext;

import java.util.List;

public class MenuShortcutCommand extends BaseCommand {

    private final MenuRegistry registry;
    private final String menu;

    public MenuShortcutCommand(MenuRegistry registry, String menu, String name, List<String> aliases) {
        super(name);
        this.registry = registry;
        this.menu = menu;
        aliases(aliases.toArray(String[]::new));
        description("Open the " + menu + " menu");
        playerOnly();
    }

    @Override
    protected void execute(CommandContext context) {
        registry.openAsPlayer(menu, context.player());
    }

    public String getMenu() {
        return menu;
    }
}
