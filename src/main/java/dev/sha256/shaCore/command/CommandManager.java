package dev.sha256.shaCore.command;

import dev.sha256.shaCore.message.Messages;
import org.bukkit.Bukkit;
import org.bukkit.Server;
import org.bukkit.command.Command;
import org.bukkit.command.CommandMap;
import org.bukkit.command.PluginIdentifiableCommand;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.logging.Level;

public class CommandManager {

    private final JavaPlugin plugin;
    private final Messages messages;
    private final CommandMap commandMap;
    private final Map<String, Command> knownCommands;
    private final Map<BaseCommand, Command> registered = new HashMap<>();
    private final Map<BaseCommand, String> owners = new HashMap<>();
    private boolean refreshQueued;

    public CommandManager(JavaPlugin plugin, Messages messages) {
        this.plugin = plugin;
        this.messages = messages;
        this.commandMap = findCommandMap(plugin.getServer());
        this.knownCommands = findKnownCommands(commandMap);
    }

    public void register(BaseCommand command) {
        register(command, plugin.getName());
    }

    public void register(BaseCommand command, String owner) {
        if (registered.containsKey(command)) {
            return;
        }
        Command bukkitCommand = new RegisteredCommand(command, messages);
        commandMap.register(owner.toLowerCase(Locale.ROOT), bukkitCommand);
        registered.put(command, bukkitCommand);
        owners.put(command, owner);
        queueRefresh();
    }

    public void unregister(BaseCommand command) {
        Command bukkitCommand = registered.remove(command);
        owners.remove(command);
        if (bukkitCommand == null) {
            return;
        }
        bukkitCommand.unregister(commandMap);
        knownCommands.values().removeIf(known -> known == bukkitCommand);
        queueRefresh();
    }

    public boolean ownsName(BaseCommand command) {
        Command bukkitCommand = registered.get(command);
        return bukkitCommand != null && knownCommands.get(command.getName()) == bukkitCommand;
    }

    public List<CommandClash> findModuleClashes() {
        List<CommandClash> clashes = new ArrayList<>();
        owners.forEach((command, owner) -> {
            Command other = knownCommands.get(command.getName());
            if (!owner.equals(plugin.getName()) && other != null && !ownsName(command)) {
                clashes.add(new CommandClash(command.getName(), owner,
                        other instanceof PluginIdentifiableCommand known ? known.getPlugin().getName() : null));
            }
        });
        clashes.sort(Comparator.comparing(CommandClash::command));
        return clashes;
    }

    public int getRegisteredCount() {
        return registered.size();
    }

    public void unregisterAll() {
        new ArrayList<>(registered.keySet()).forEach(this::unregister);
    }

    private void queueRefresh() {
        if (refreshQueued || !plugin.isEnabled()) {
            return;
        }
        refreshQueued = true;
        Bukkit.getScheduler().runTask(plugin, () -> {
            refreshQueued = false;
            refresh();
        });
    }

    private void refresh() {
        Server server = plugin.getServer();
        try {
            Method sync = server.getClass().getDeclaredMethod("syncCommands");
            sync.setAccessible(true);
            sync.invoke(server);
        } catch (ReflectiveOperationException e) {
            plugin.getLogger().log(Level.WARNING, "Could not sync commands with the server", e);
        }
        Bukkit.getOnlinePlayers().forEach(Player::updateCommands);
    }

    private static CommandMap findCommandMap(Server server) {
        try {
            Method method = server.getClass().getMethod("getCommandMap");
            return (CommandMap) method.invoke(server);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Could not access the server's command map", e);
        }
    }

    @SuppressWarnings("unchecked")
    private static Map<String, Command> findKnownCommands(CommandMap commandMap) {
        Class<?> type = commandMap.getClass();
        while (type != null) {
            try {
                Field field = type.getDeclaredField("knownCommands");
                field.setAccessible(true);
                return (Map<String, Command>) field.get(commandMap);
            } catch (NoSuchFieldException e) {
                type = type.getSuperclass();
            } catch (IllegalAccessException e) {
                throw new IllegalStateException("Could not access known commands", e);
            }
        }
        throw new IllegalStateException("Could not find known commands in " + commandMap.getClass().getName());
    }
}
