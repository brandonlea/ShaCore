package dev.sha256.shaCore;

import dev.sha256.shaCore.command.CommandManager;
import dev.sha256.shaCore.config.ConfigManager;
import dev.sha256.shaCore.core.Core;
import dev.sha256.shaCore.core.CoreConfig;
import dev.sha256.shaCore.economy.EconomyService;
import dev.sha256.shaCore.menu.MenuRegistry;
import dev.sha256.shaCore.message.Messages;
import dev.sha256.shaCore.module.ModuleManager;
import dev.sha256.shaCore.player.PlayerDataManager;
import dev.sha256.shaCore.region.RegionManager;
import dev.sha256.shaCore.util.ChatPrompt;
import org.bukkit.plugin.java.JavaPlugin;

public final class ShaCore extends JavaPlugin {

    private static ShaCore instance;

    private Core core;

    @Override
    public void onEnable() {
        // Plugin startup logic

        instance = this;
        core = new Core(this);
        core.start();
    }

    @Override
    public void onDisable() {
        // Plugin shutdown logic

        core.stop();
        instance = null;
    }

    public static ShaCore get() {
        return instance;
    }

    public Core getCore() {
        return core;
    }

    public CoreConfig getCoreConfig() {
        return core.getConfig();
    }

    public ModuleManager getModules() {
        return core.getModules();
    }

    public ConfigManager getConfigManager() {
        return core.getConfigManager();
    }

    public MenuRegistry getMenuRegistry() {
        return core.getMenuRegistry();
    }

    public Messages getMessages() {
        return core.getMessages();
    }

    public CommandManager getCommandManager() {
        return core.getCommandManager();
    }

    public PlayerDataManager getPlayerData() {
        return core.getPlayerData();
    }

    public RegionManager getRegions() {
        return core.getRegions();
    }

    public EconomyService getEconomy() {
        return core.getEconomy();
    }

    public ChatPrompt getChatPrompt() {
        return core.getChatPrompt();
    }
}
