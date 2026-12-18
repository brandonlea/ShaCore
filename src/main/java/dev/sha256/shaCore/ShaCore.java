package dev.sha256.shaCore;

import dev.sha256.shaCore.command.CommandManager;
import dev.sha256.shaCore.config.ConfigManager;
import dev.sha256.shaCore.core.Core;
import dev.sha256.shaCore.core.command.ShaCoreCommand;
import dev.sha256.shaCore.debug.PlayerListener;
import dev.sha256.shaCore.menu.MenuListener;
import dev.sha256.shaCore.menu.MenuRegistry;
import dev.sha256.shaCore.message.Messages;
import dev.sha256.shaCore.module.ModuleManager;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;

public final class ShaCore extends JavaPlugin {

    private Core core;
    private ConfigManager configManager;
    private Messages messages;
    private CommandManager commandManager;
    private MenuRegistry menuRegistry;
    private ModuleManager modules;

    @Override
    public void onEnable() {
        // Plugin startup logic

        core = new Core("ShaCore", 0.01, this);
        configManager = new ConfigManager();
        messages = configManager.register(new Messages(this));
        commandManager = new CommandManager(this, messages);
        menuRegistry = new MenuRegistry(this, configManager);

        commandManager.register(new ShaCoreCommand(this));

        modules = new ModuleManager(this, commandManager);
        modules.loadAll(new File(getDataFolder(), "modules"));

        core.start();

        getServer().getPluginManager().registerEvents(new MenuListener(), this);
        getServer().getPluginManager().registerEvents(new PlayerListener(), this);
    }

    @Override
    public void onDisable() {
        // Plugin shutdown logic

        core.stop();
        modules.disableAll();
        commandManager.unregisterAll();
    }


    public Core getCore() {
        return core;
    }

    public ModuleManager getModules() {
        return modules;
    }

    public ConfigManager getConfigManager() {
        return configManager;
    }

    public MenuRegistry getMenuRegistry() {
        return menuRegistry;
    }

    public Messages getMessages() {
        return messages;
    }

    public CommandManager getCommandManager() {
        return commandManager;
    }
}
