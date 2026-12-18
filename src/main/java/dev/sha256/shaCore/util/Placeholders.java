package dev.sha256.shaCore.util;

import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.lang.reflect.Method;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;

public final class Placeholders {

    private static final Map<String, Function<Player, String>> PLACEHOLDERS = new ConcurrentHashMap<>();
    private static Method placeholderApi;
    private static boolean placeholderApiMissing;

    static {
        register("player", Player::getName);
        register("player_displayname", Player::getDisplayName);
        register("uuid", player -> player.getUniqueId().toString());
        register("world", player -> player.getWorld().getName());
        register("online", player -> String.valueOf(Bukkit.getOnlinePlayers().size()));
        register("max_players", player -> String.valueOf(Bukkit.getMaxPlayers()));
    }

    private Placeholders() {
    }

    public static void register(String key, Function<Player, String> value) {
        PLACEHOLDERS.put(key.toLowerCase(Locale.ROOT), value);
    }

    public static void unregister(String key) {
        PLACEHOLDERS.remove(key.toLowerCase(Locale.ROOT));
    }

    public static String apply(Player player, String text) {
        if (player == null || text == null || text.indexOf('%') < 0) {
            return text;
        }

        String result = text;
        for (Map.Entry<String, Function<Player, String>> entry : PLACEHOLDERS.entrySet()) {
            String token = "%" + entry.getKey() + "%";
            if (result.contains(token)) {
                result = result.replace(token, String.valueOf(entry.getValue().apply(player)));
            }
        }
        return applyPlaceholderApi(player, result);
    }

    public static List<String> apply(Player player, List<String> lines) {
        return lines.stream().map(line -> apply(player, line)).toList();
    }

    public static ItemStack apply(Player player, ItemStack item) {
        ItemStack copy = item.clone();
        ItemMeta meta = copy.getItemMeta();
        if (player == null || meta == null) {
            return copy;
        }
        if (meta.hasDisplayName()) {
            meta.setDisplayName(apply(player, meta.getDisplayName()));
        }
        if (meta.hasLore()) {
            meta.setLore(apply(player, meta.getLore()));
        }
        copy.setItemMeta(meta);
        return copy;
    }

    private static String applyPlaceholderApi(Player player, String text) {
        if (text.indexOf('%') < 0 || placeholderApiMissing || Bukkit.getServer() == null
                || !Bukkit.getPluginManager().isPluginEnabled("PlaceholderAPI")) {
            return text;
        }
        try {
            if (placeholderApi == null) {
                placeholderApi = Class.forName("me.clip.placeholderapi.PlaceholderAPI")
                        .getMethod("setPlaceholders", OfflinePlayer.class, String.class);
            }
            return (String) placeholderApi.invoke(null, player, text);
        } catch (ReflectiveOperationException | LinkageError e) {
            placeholderApiMissing = true;
            return text;
        }
    }
}
