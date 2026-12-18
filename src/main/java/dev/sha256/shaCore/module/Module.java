package dev.sha256.shaCore.module;

import dev.sha256.shaCore.command.BaseCommand;
import dev.sha256.shaCore.command.CommandManager;
import dev.sha256.shaCore.config.ConfigManager;
import dev.sha256.shaCore.config.IConfig;
import dev.sha256.shaCore.player.PlayerDataManager;
import dev.sha256.shaCore.util.Placeholders;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Listener;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

public abstract class Module implements IModule {

    private JavaPlugin plugin;
    private ModuleDescription description;
    private File dataFolder;
    private ClassLoader classLoader;
    private final List<Listener> listeners = new ArrayList<>();
    private boolean enabled;

    private final ConfigManager configs = new ConfigManager();
    private final List<BaseCommand> commands = new ArrayList<>();
    private final List<String> placeholders = new ArrayList<>();
    private CommandManager commandManager;
    private PlayerDataManager playerData;

    protected void registerPlaceholder(String key, Function<Player, String> value) {
        Placeholders.register(key, value);
        placeholders.add(key);
    }

    protected ConfigurationSection getPlayerData(Player player) {
        return playerData.get(player).section("modules." + getName());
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

    protected void registerListener(Listener listener) {
        plugin.getServer().getPluginManager().registerEvents(listener, plugin);
        listeners.add(listener);
    }

    protected void registerCommand(BaseCommand command) {
        commandManager.register(command, getName());
        commands.add(command);
    }

    private void cleanup() {
        listeners.forEach(HandlerList::unregisterAll);
        listeners.clear();
        commands.forEach(commandManager::unregister);
        commands.clear();
        placeholders.forEach(Placeholders::unregister);
        placeholders.clear();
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
}
