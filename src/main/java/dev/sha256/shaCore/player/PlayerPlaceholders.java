package dev.sha256.shaCore.player;

import dev.sha256.shaCore.message.Messages;
import dev.sha256.shaCore.util.Placeholders;

import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.function.ToLongFunction;

public final class PlayerPlaceholders {

    private PlayerPlaceholders() {
    }

    public static void register(PlayerDataManager manager, Messages messages) {
        date(manager, messages, "first_join", PlayerData::getFirstJoin);
        date(manager, messages, "last_join", PlayerData::getLastJoin);
    }

    public static String format(long millis, String pattern) {
        DateTimeFormatter formatter;
        try {
            formatter = DateTimeFormatter.ofPattern(pattern);
        } catch (IllegalArgumentException e) {
            formatter = DateTimeFormatter.ISO_LOCAL_DATE;
        }
        return formatter.withZone(ZoneId.systemDefault()).format(Instant.ofEpochMilli(millis));
    }

    private static void date(PlayerDataManager manager, Messages messages, String key, ToLongFunction<PlayerData> value) {
        Placeholders.register(key, player -> {
            PlayerData data = manager.get(player);
            return data == null ? "" : format(value.applyAsLong(data), messages.raw("date-format"));
        });
    }
}
