package dev.sha256.shaCore.core;

import dev.sha256.shaCore.ShaCore;
import dev.sha256.shaCore.command.CommandManager;
import dev.sha256.shaCore.config.ConfigManager;
import dev.sha256.shaCore.core.command.ShaCoreCommand;
import dev.sha256.shaCore.core.event.ShaCoreReloadEvent;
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
import dev.sha256.shaCore.region.RegionListener;
import dev.sha256.shaCore.region.RegionManager;
import dev.sha256.shaCore.util.ChatPrompt;
import dev.sha256.shaCore.util.Placeholders;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.event.Listener;

import java.io.File;

public class Core {

    private final ShaCore plugin;
    private final CoreConsole console;

    private ConfigManager configManager;
    private CoreConfig config;
    private Messages messages;
    private CommandManager commandManager;
    private ChatPrompt chatPrompt;
    private EconomyManager economy;
    private MenuRegistry menuRegistry;
    private PlayerDataManager playerData;
    private RegionManager regions;
    private ModuleManager modules;

    public Core(ShaCore plugin) {
        this.plugin = plugin;
        this.console = new CoreConsole(this);
    }

    public void start() {
        loadConfigs();
        loadCommands();
        loadEconomy();
        loadMenus();
        commandManager.register(new ShaCoreCommand(plugin));
        loadPlayerData();
        loadRegions();
        loadModules();
        registerListeners();
        regions.start();
        Bukkit.getScheduler().runTask(plugin, console::showStarted);
    }

    public void stop() {
        if (modules != null) {
            modules.disableAll();
        }
        if (playerData != null) {
            playerData.shutdown();
        }
        if (commandManager != null) {
            commandManager.unregisterAll();
        }
        console.showStopped();
    }

    public void reload(CommandSender sender) {
        configManager.reloadAll();
        menuRegistry.loadAll();
        modules.reloadAll();
        regions.refresh();
        Bukkit.getPluginManager().callEvent(new ShaCoreReloadEvent(sender));
    }

    private void loadConfigs() {
        configManager = new ConfigManager();
        config = configManager.register(new CoreConfig(plugin));
        messages = configManager.register(new Messages(plugin));
    }

    private void loadCommands() {
        commandManager = new CommandManager(plugin, messages);
        chatPrompt = new ChatPrompt(plugin, messages);
    }

    private void loadEconomy() {
        economy = new EconomyManager(plugin.getLogger());
        Bukkit.getScheduler().runTask(plugin, economy::hook);
        Placeholders.register("balance", player -> economy.format(economy.getBalance(player)));
    }

    private void loadMenus() {
        menuRegistry = new MenuRegistry(plugin, configManager, messages, economy, commandManager);
        menuRegistry.loadAll();
    }

    private void loadPlayerData() {
        playerData = new PlayerDataManager(plugin, config.getAutosaveMinutes());
        playerData.start();
        PlayerPlaceholders.register(playerData, messages);
        listen(new PlayerDataListener(playerData, plugin.getLogger()));
    }

    private void loadRegions() {
        regions = new RegionManager(plugin, configManager, config, menuRegistry, playerData);
    }

    private void loadModules() {
        modules = new ModuleManager(plugin, commandManager, playerData);
        modules.loadAll(new File(plugin.getDataFolder(), "modules"), config.getDisabledModules());
    }

    private void registerListeners() {
        listen(new MenuListener());
        listen(new AnvilListener());
        listen(chatPrompt);
        listen(new RegionListener(regions, messages));
    }

    private void listen(Listener listener) {
        Bukkit.getPluginManager().registerEvents(listener, plugin);
    }

    public String getVersion() {
        return plugin.getDescription().getVersion();
    }

    public ShaCore getPlugin() {
        return plugin;
    }

    public ConfigManager getConfigManager() {
        return configManager;
    }

    public CoreConfig getConfig() {
        return config;
    }

    public Messages getMessages() {
        return messages;
    }

    public CommandManager getCommandManager() {
        return commandManager;
    }

    public ChatPrompt getChatPrompt() {
        return chatPrompt;
    }

    public EconomyService getEconomy() {
        return economy;
    }

    public MenuRegistry getMenuRegistry() {
        return menuRegistry;
    }

    public PlayerDataManager getPlayerData() {
        return playerData;
    }

    public RegionManager getRegions() {
        return regions;
    }

    public ModuleManager getModules() {
        return modules;
    }
}
