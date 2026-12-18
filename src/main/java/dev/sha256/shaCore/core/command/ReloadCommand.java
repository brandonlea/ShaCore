package dev.sha256.shaCore.core.command;

import dev.sha256.shaCore.ShaCore;
import dev.sha256.shaCore.command.BaseCommand;
import dev.sha256.shaCore.command.CommandContext;

public class ReloadCommand extends BaseCommand {

    private final ShaCore plugin;

    public ReloadCommand(ShaCore plugin) {
        super("reload");
        this.plugin = plugin;
        aliases("rl");
        permission("shacore.admin.reload");
        description("Reload configs and modules");
    }

    @Override
    protected void execute(CommandContext context) {
        plugin.getConfigManager().reloadAll();
        plugin.getMenuRegistry().loadAll();
        plugin.getModules().reloadAll();
        context.message("reloaded");
    }
}
