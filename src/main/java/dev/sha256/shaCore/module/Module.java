package dev.sha256.shaCore.module;

import dev.sha256.shaCore.ShaCore;
import dev.sha256.shaCore.command.BaseCommand;
import dev.sha256.shaCore.command.CommandManager;
import dev.sha256.shaCore.config.ConfigManager;
import dev.sha256.shaCore.config.IConfig;
import dev.sha256.shaCore.economy.EconomyService;
import dev.sha256.shaCore.menu.MenuCondition;
import dev.sha256.shaCore.module.event.ModuleDisableEvent;
import dev.sha256.shaCore.module.event.ModuleEnableEvent;
import dev.sha256.shaCore.player.PlayerDataManager;
import dev.sha256.shaCore.region.RegionManager;
import dev.sha256.shaCore.util.Placeholders;
import org.bukkit.Bukkit;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Listener;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitScheduler;
import org.bukkit.scheduler.BukkitTask;

import java.io.File;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.logging.Logger;

public abstract class Module implements IModule {

    private JavaPlugin plugin;
    private ModuleDescription description;
    private File dataFolder;
    private ClassLoader classLoader;
    private final List<Listener> listeners = new ArrayList<>();
    private boolean enabled;

    private Logger logger;

    private final ConfigManager configs = new ConfigManager();
    private final List<BaseCommand> commands = new ArrayList<>();
    private final List<String> placeholders = new ArrayList<>();
    private final Map<String, MenuCondition> requirements = new HashMap<>();
    private final List<BukkitTask> tasks = new ArrayList<>();
    private CommandManager commandManager;
    private PlayerDataManager playerData;

    protected void registerPlaceholder(String key, Function<Player, String> value) {
        Placeholders.register(key, value);
        placeholders.add(key);
    }

    protected void registerRequirement(String name, MenuCondition requirement) {
        ((ShaCore) plugin).getMenuRegistry().registerCondition(name, requirement);
        requirements.put(name, requirement);
    }

    protected ConfigurationSection getPlayerData(Player player) {
        return playerData.get(player).section("modules." + getName());
    }

    protected EconomyService getEconomy() {
        return ((ShaCore) plugin).getEconomy();
    }

    protected RegionManager getRegions() {
        return ((ShaCore) plugin).getRegions();
    }

    protected PlayerDataManager getPlayerDataManager() {
        return playerData;
    }

    protected <T extends IConfig> T registerConfig(T config) {
        return configs.register(config);
    }

    public final void init(JavaPlugin plugin, ModuleDescription description, File dataFolder,
                           ClassLoader classLoader, CommandManager commandManager, PlayerDataManager playerData) {
        if(this.plugin != null) {
            throw new IllegalStateException("Module has already been initialized");
        }
        this.plugin = plugin;
        this.description = description;
        this.dataFolder = dataFolder;
        this.classLoader = classLoader;
        this.commandManager = commandManager;
        this.playerData = playerData;
        this.logger = plugin.getLogger();
    }

    protected abstract void onStart();

    protected abstract void onStop();


    @Override
    public void enable() {
        if(enabled) {
            return;
        }

        dataFolder.mkdirs();

        try {
            onStart();
            enabled = true;
            Bukkit.getPluginManager().callEvent(new ModuleEnableEvent(this));
        } catch (RuntimeException e) {
            cleanup();
            throw e;
        }
    }

    @Override
    public void disable() {
        if(!enabled) {
            return;
        }

        try {
            Bukkit.getPluginManager().callEvent(new ModuleDisableEvent(this));
            onStop();
        } finally {
            cleanup();
            enabled = false;
        }
    }

    @Override
    public void reload() {
        disable();
        enable();
    }

    protected BukkitTask runTask(Runnable task) {
        return track(scheduler().runTask(plugin, task));
    }

    protected BukkitTask runLater(Runnable task, long delayTicks) {
        return track(scheduler().runTaskLater(plugin, task, delayTicks));
    }

    protected BukkitTask runTimer(Runnable task, long delayTicks, long periodTicks) {
        return track(scheduler().runTaskTimer(plugin, task, delayTicks, periodTicks));
    }

    protected BukkitTask runAsync(Runnable task) {
        return track(scheduler().runTaskAsynchronously(plugin, task));
    }

    protected BukkitTask runAsyncLater(Runnable task, long delayTicks) {
        return track(scheduler().runTaskLaterAsynchronously(plugin, task, delayTicks));
    }

    protected BukkitTask runAsyncTimer(Runnable task, long delayTicks, long periodTicks) {
        return track(scheduler().runTaskTimerAsynchronously(plugin, task, delayTicks, periodTicks));
    }

    private BukkitScheduler scheduler() {
        return plugin.getServer().getScheduler();
    }

    private BukkitTask track(BukkitTask task) {
        BukkitScheduler scheduler = scheduler();
        tasks.removeIf(old -> old.isCancelled()
                || (!scheduler.isQueued(old.getTaskId()) && !scheduler.isCurrentlyRunning(old.getTaskId())));
        tasks.add(task);
        return task;
    }

    protected void registerListener(Listener listener) {
        plugin.getServer().getPluginManager().registerEvents(listener, plugin);
        listeners.add(listener);
    }

    protected void registerCommand(BaseCommand command) {
        commandManager.register(command, getName());
        commands.add(command);
    }

    private void cleanup() {
        tasks.forEach(BukkitTask::cancel);
        tasks.clear();
        listeners.forEach(HandlerList::unregisterAll);
        listeners.clear();
        commands.forEach(commandManager::unregister);
        commands.clear();
        placeholders.forEach(Placeholders::unregister);
        placeholders.clear();
        requirements.forEach(((ShaCore) plugin).getMenuRegistry()::unregisterCondition);
        requirements.clear();
        configs.clear();
    }

    @Override
    public String getName() {
        return description.name();
    }

    @Override
    public boolean isEnabled() {
        return enabled;
    }

    public JavaPlugin getPlugin() {
        return plugin;
    }

    public ModuleDescription getDescription() {
        return description;
    }

    public File getDataFolder() {
        return dataFolder;
    }

    public InputStream getResource(String path) {
        return classLoader.getResourceAsStream(path);
    }

    public Logger getLogger() {
        return logger;
    }
}
