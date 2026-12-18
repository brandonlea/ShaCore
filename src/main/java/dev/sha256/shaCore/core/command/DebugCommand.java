package dev.sha256.shaCore.core.command;

import dev.sha256.shaCore.ShaCore;
import dev.sha256.shaCore.command.BaseCommand;
import dev.sha256.shaCore.command.CommandContext;
import dev.sha256.shaCore.module.Module;
import org.bukkit.Bukkit;

import java.util.Collection;

public class DebugCommand extends BaseCommand {

    private final ShaCore plugin;

    public DebugCommand(ShaCore plugin) {
        super("debug");
        this.plugin = plugin;
        permission("shacore.admin.debug");
        description("Show what ShaCore has loaded");
    }

    @Override
    protected void execute(CommandContext context) {
        Collection<Module> modules = plugin.getModules().getModules();
        long enabled = modules.stream().filter(Module::isEnabled).count();
        Runtime runtime = Runtime.getRuntime();
        long usedMb = (runtime.totalMemory() - runtime.freeMemory()) / 1024 / 1024;
        long maxMb = runtime.maxMemory() / 1024 / 1024;

        context.message("debug-header", "version", plugin.getDescription().getVersion());
        line(context, "Server", Bukkit.getName() + " " + Bukkit.getBukkitVersion());
        line(context, "Modules", enabled + " enabled of " + modules.size());
        line(context, "Commands", plugin.getCommandManager().getRegisteredCount() + " registered");
        line(context, "Menus", plugin.getMenuRegistry().getNames().size() + " loaded");
        line(context, "Player data", plugin.getPlayerData().getLoadedCount() + " loaded, "
                + Bukkit.getOnlinePlayers().size() + " online");
        line(context, "Economy", plugin.getEconomy().isEnabled() ? "&aVault hooked" : "&coff");
        line(context, "PlaceholderAPI", Bukkit.getPluginManager().isPluginEnabled("PlaceholderAPI") ? "&ahooked" : "&coff");
        line(context, "Memory", usedMb + " MB used of " + maxMb + " MB");
        line(context, "Java", System.getProperty("java.version"));
    }

    private static void line(CommandContext context, String key, String value) {
        context.sender().sendMessage(context.messages().raw("player-info-line", "key", key, "value", value));
    }
}
