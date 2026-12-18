package dev.sha256.shaCore.util;

import dev.sha256.shaCore.message.Messages;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.AsyncPlayerChatEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Consumer;

public class ChatPrompt implements Listener {

    private final JavaPlugin plugin;
    private final Messages messages;
    private final Map<UUID, Prompt> prompts = new ConcurrentHashMap<>();

    public ChatPrompt(JavaPlugin plugin, Messages messages) {
        this.plugin = plugin;
        this.messages = messages;
    }

    public void ask(Player player, String message, Consumer<String> onAnswer) {
        ask(player, message, onAnswer, () -> {
        });
    }

    public void ask(Player player, String message, Consumer<String> onAnswer, Runnable onCancel) {
        prompts.put(player.getUniqueId(), new Prompt(onAnswer, onCancel));
        player.sendMessage(message);
    }

    @EventHandler(priority = EventPriority.LOWEST)
    public void onChat(AsyncPlayerChatEvent event) {
        Player player = event.getPlayer();
        Prompt prompt = prompts.remove(player.getUniqueId());
        if (prompt == null) {
            return;
        }
        event.setCancelled(true);
        String answer = event.getMessage().trim();

        Bukkit.getScheduler().runTask(plugin, () -> {
            if (answer.equalsIgnoreCase("cancel")) {
                messages.send(player, "prompt-cancelled");
                prompt.onCancel().run();
                return;
            }
            prompt.onAnswer().accept(answer);
        });
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        prompts.remove(event.getPlayer().getUniqueId());
    }

    private record Prompt(Consumer<String> onAnswer, Runnable onCancel) {
    }
}
