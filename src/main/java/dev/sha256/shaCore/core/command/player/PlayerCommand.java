package dev.sha256.shaCore.core.command.player;

import dev.sha256.shaCore.ShaCore;
import dev.sha256.shaCore.command.BaseCommand;
import dev.sha256.shaCore.command.CommandContext;
import dev.sha256.shaCore.command.argument.ArgumentType;
import dev.sha256.shaCore.message.Messages;
import dev.sha256.shaCore.player.PlayerData;
import dev.sha256.shaCore.player.PlayerPlaceholders;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;

import java.util.List;
import java.util.UUID;

public class PlayerCommand extends BaseCommand {

    private final ShaCore plugin;

    public PlayerCommand(ShaCore plugin) {
        super("player");
        this.plugin = plugin;
        aliases("p");
        permission("shacore.admin.player");
        description("Show a player's saved data");
        arg("name", knownName());
    }

    @Override
    protected void execute(CommandContext context) {
        String name = context.get("name");
        UUID uuid = findUuid(name);
        if (uuid == null) {
            context.message("player-no-data", "player", name);
            return;
        }

        CommandSender sender = context.sender();
        Messages messages = context.messages();
        plugin.getPlayerData().load(uuid).whenComplete((data, error) -> Bukkit.getScheduler().runTask(plugin, () -> {
            if (error != null) {
                plugin.getLogger().warning("Could not load data for " + name + ": " + error.getMessage());
            }
            if (data == null) {
                messages.send(sender, "player-no-data", "player", name);
                return;
            }
            show(sender, messages, data);
        }));
    }

    private void show(CommandSender sender, Messages messages, PlayerData data) {
        boolean online = Bukkit.getPlayer(data.getUuid()) != null;
        String pattern = messages.raw("date-format");
        ConfigurationSection modules = data.getConfig().getConfigurationSection("modules");
        String moduleNames = modules == null || modules.getKeys(false).isEmpty()
                ? "none" : String.join(", ", modules.getKeys(false));

        messages.send(sender, "player-info-header", "player", data.getName(),
                "status", messages.raw(online ? "player-online" : "player-offline"));
        sender.sendMessage(messages.raw("player-info-line", "key", "UUID", "value", data.getUuid()));
        sender.sendMessage(messages.raw("player-info-line", "key", "First join",
                "value", PlayerPlaceholders.format(data.getFirstJoin(), pattern)));
        sender.sendMessage(messages.raw("player-info-line", "key", "Last join",
                "value", PlayerPlaceholders.format(data.getLastJoin(), pattern)));
        sender.sendMessage(messages.raw("player-info-line", "key", "Module data", "value", moduleNames));
    }

    private static UUID findUuid(String name) {
        Player online = Bukkit.getPlayerExact(name);
        if (online != null) {
            return online.getUniqueId();
        }
        for (OfflinePlayer player : Bukkit.getOfflinePlayers()) {
            if (name.equalsIgnoreCase(player.getName())) {
                return player.getUniqueId();
            }
        }
        return null;
    }

    private static ArgumentType<String> knownName() {
        return new ArgumentType<>() {
            @Override
            public String parse(CommandSender sender, String input) {
                return input;
            }

            @Override
            public List<String> suggest(CommandSender sender) {
                return Bukkit.getOnlinePlayers().stream().map(Player::getName).toList();
            }
        };
    }
}
