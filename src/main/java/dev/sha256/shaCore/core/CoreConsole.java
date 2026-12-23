package dev.sha256.shaCore.core;

import dev.sha256.shaCore.module.Module;
import dev.sha256.shaCore.util.ColorUtil;
import org.bukkit.Bukkit;

import java.util.Collection;
import java.util.stream.Collectors;

class CoreConsole {

    private static final String LINE = "&8&m----------------------------------------";

    private final Core core;

    CoreConsole(Core core) {
        this.core = core;
    }

    void showStarted() {
        print(LINE);
        print("  &a&lShaCore &7v" + core.getVersion() + " &8- &aEnabled");
        print("");
        row("Modules", modules(core.getModules().getModules()));
        row("Menus", "&f" + core.getMenuRegistry().getNames().size() + " loaded");
        row("Regions", "&f" + core.getRegions().getRegions().size() + " loaded");
        row("Economy", status(core.getEconomy().isEnabled()));
        row("Placeholders", status(Bukkit.getPluginManager().isPluginEnabled("PlaceholderAPI")));
        print(LINE);
        core.getCommandManager().findModuleClashes()
                .forEach(clash -> core.getPlugin().getLogger().warning(clash.describe()));
    }

    void showStopped() {
        print("  &a&lShaCore &7v" + core.getVersion() + " &8- &cDisabled");
    }

    static String modules(Collection<Module> modules) {
        if (modules.isEmpty()) {
            return "&7none";
        }
        return modules.stream()
                .map(module -> module(module.getName(), module.getDescription().version(), module.isEnabled()))
                .collect(Collectors.joining("&8, "));
    }

    static String module(String name, String version, boolean enabled) {
        return enabled ? "&a" + name + " &7" + version : "&c" + name + " " + version + " (failed)";
    }

    private static String status(boolean hooked) {
        return hooked ? "&ahooked" : "&7not found";
    }

    private static void row(String name, String value) {
        print("  &7" + String.format("%-14s", name) + value);
    }

    private static void print(String text) {
        Bukkit.getConsoleSender().sendMessage(ColorUtil.color(text));
    }
}
