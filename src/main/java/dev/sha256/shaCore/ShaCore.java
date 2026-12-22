package dev.sha256.shaCore;

import dev.sha256.shaCore.command.CommandManager;
import dev.sha256.shaCore.config.ConfigManager;
import dev.sha256.shaCore.core.Core;
import dev.sha256.shaCore.core.CoreConfig;
import dev.sha256.shaCore.core.command.ShaCoreCommand;
import dev.sha256.shaCore.economy.EconomyManager;
import dev.sha256.shaCore.economy.EconomyService;
import dev.sha256.shaCore.menu.MenuListener;
import dev.sha256.shaCore.menu.MenuRegistry;
import dev.sha256.shaCore.menu.anvil.AnvilListener;
import dev.sha256.shaCore.message.Messages;
import dev.sha256.shaCore.module.ModuleManager;
import dev.sha256.shaCore.player.PlayerDataListener;
import dev.sha256.shaCore.player.PlayerDataManager;
import dev.sha256.shaCore.player.PlayerPlaceholders;
import dev.sha256.shaCore.util.ChatPrompt;
import dev.sha256.shaCore.util.Placeholders;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;

public final class ShaCore extends JavaPlugin {

    private Core core;
    private CoreConfig coreConfig;
    private ConfigManager configManager;
    private Messages messages;
    private CommandManager commandManager;
    private ChatPrompt chatPrompt;
    private MenuRegistry menuRegistry;
    private ModuleManager modules;
    private PlayerDataManager playerData;
    private EconomyManager economy;

    @Override
    public void onEnable() {
        // Plugin startup logic

        core = new Core("ShaCore", 0.01, this);
        configManager = new ConfigManager();
        coreConfig = configManager.register(new CoreConfig(this));
        messages = configManager.register(new Messages(this));
        commandManager = new CommandManager(this, messages);
        chatPrompt = new ChatPrompt(this, messages);
        economy = new EconomyManager(getLogger());
        getServer().getScheduler().runTask(this, economy::hook);
        Placeholders.register("balance", player -> economy.format(economy.getBalance(player)));
        menuRegistry = new MenuRegistry(this, configManager, messages, economy, commandManager);
        menuRegistry.loadAll();

        commandManager.register(new ShaCoreCommand(this));

        playerData = new PlayerDataManager(this, coreConfig.getAutosaveMinutes());
        playerData.start();
        PlayerPlaceholders.register(playerData, messages);
        getServer().getPluginManager().registerEvents(new PlayerDataListener(playerData, getLogger()), this);

        modules = new ModuleManager(this, commandManager, playerData);
        modules.loadAll(new File(getDataFolder(), "modules"), coreConfig.getDisabledModules());

        core.start();

        getServer().getPluginManager().registerEvents(new MenuListener(), this);
        getServer().getPluginManager().registerEvents(new AnvilListener(), this);
        getServer().getPluginManager().registerEvents(chatPrompt, this);
    }

    @Override
    public void onDisable() {
        // Plugin shutdown logic

        core.stop();
        modules.disableAll();
        playerData.shutdown();
        commandManager.unregisterAll();
    }


    public Core getCore() {
        return core;
    }

    public CoreConfig getCoreConfig() {
        return coreConfig;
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

    public PlayerDataManager getPlayerData() {
        return playerData;
    }

    public EconomyService getEconomy() {
        return economy;
    }

    public ChatPrompt getChatPrompt() {
        return chatPrompt;
    }
}
