package dev.sha256.shaCore.menu.action;

import java.util.Locale;
import java.util.regex.Pattern;

public record SoundEffect(String key, float volume, float pitch) {

    private static final Pattern KEY = Pattern.compile("([a-z0-9_.-]+:)?[a-z0-9_./-]+");

    public static SoundEffect parse(String text) {
        String[] parts = text.trim().split("\\s+");
        String key = parts[0].toLowerCase(Locale.ROOT);
        if (parts.length > 3 || !KEY.matcher(key).matches()) {
            return null;
        }
        try {
            float volume = parts.length > 1 ? Float.parseFloat(parts[1]) : 1;
            float pitch = parts.length > 2 ? Float.parseFloat(parts[2]) : 1;
            return volume > 0 && pitch > 0 ? new SoundEffect(key, volume, pitch) : null;
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
