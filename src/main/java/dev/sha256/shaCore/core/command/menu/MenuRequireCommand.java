package dev.sha256.shaCore.core.command.menu;

import dev.sha256.shaCore.ShaCore;
import dev.sha256.shaCore.command.BaseCommand;
import dev.sha256.shaCore.command.CommandContext;
import dev.sha256.shaCore.command.argument.Args;
import dev.sha256.shaCore.menu.MenuRegistry;
import dev.sha256.shaCore.menu.config.MenuConfig;

import java.util.List;

public class MenuRequireCommand extends BaseCommand {

    private final ShaCore plugin;

    public MenuRequireCommand(ShaCore plugin) {
        super("require");
        this.plugin = plugin;
        aliases("requirements");
        permission("shacore.admin.menu.edit");
        description("Set what players need to open a menu, split with ; or none");
        arg("name", MenuArgs.menu(plugin));
        optionalArg("requirements", Args.text());
    }

    @Override
    protected void execute(CommandContext context) {
        MenuRegistry registry = plugin.getMenuRegistry();
        MenuConfig config = registry.get(context.get("name"));

        if (context.has("requirements")) {
            List<String> requirements = MenuConfig.parseActions(context.get("requirements"));
            String invalid = registry.findInvalidRequirement(requirements).orElse(null);
            if (invalid != null) {
                context.message("menu-requirement-invalid", "input", invalid,
                        "choices", String.join(", ", registry.getRequirementNames()));
                return;
            }
            config.setRequirements(requirements);
            config.save();
        }

        List<String> requirements = config.getRequirements();
        context.message("menu-requirements", "menu", config.getName(),
                "requirements", requirements.isEmpty() ? "nothing" : String.join("; ", requirements));
    }
}
