package dev.sha256.shaCore.core.command;

import org.bukkit.Bukkit;
import dev.sha256.shaCore.ShaCore;
import dev.sha256.shaCore.command.BaseCommand;
import dev.sha256.shaCore.command.CommandContext;
import dev.sha256.shaCore.core.event.ShaCoreReloadEvent;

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
        Bukkit.getPluginManager().callEvent(new ShaCoreReloadEvent(context.sender()));
        context.message("reloaded");
    }
}
