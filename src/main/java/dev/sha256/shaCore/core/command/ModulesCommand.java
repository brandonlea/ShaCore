package dev.sha256.shaCore.core.command;

import dev.sha256.shaCore.ShaCore;
import dev.sha256.shaCore.command.BaseCommand;
import dev.sha256.shaCore.command.CommandContext;
import dev.sha256.shaCore.module.Module;

import java.util.Collection;

public class ModulesCommand extends BaseCommand {

    private final ShaCore plugin;

    public ModulesCommand(ShaCore plugin) {
        super("modules");
        this.plugin = plugin;
        permission("shacore.admin.modules");
        description("List loaded modules");
    }

    @Override
    protected void execute(CommandContext context) {
        Collection<Module> modules = plugin.getModules().getModules();
        context.message("modules-header", "count", modules.size());
        for (Module module : modules) {
            context.sender().sendMessage(context.messages().raw("modules-line",
                    "status", module.isEnabled() ? "&a" : "&c",
                    "name", module.getName(),
                    "version", module.getDescription().version()));
        }
    }
}
