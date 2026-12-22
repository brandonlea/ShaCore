package dev.sha256.shaCore.menu.config;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Pattern;

public final class MenuCommandNames {

    private static final Pattern VALID = Pattern.compile("[a-z0-9_-]{1,32}");

    private MenuCommandNames() {
    }

    public static String normalize(String raw) {
        if (raw == null) {
            return null;
        }
        String name = raw.trim();
        if (name.startsWith("/")) {
            name = name.substring(1);
        }
        name = name.toLowerCase(Locale.ROOT);
        return VALID.matcher(name).matches() ? name : null;
    }

    public static boolean isNone(String raw) {
        return raw == null || raw.isBlank() || raw.trim().equalsIgnoreCase("none");
    }

    public static List<String> aliases(String command, List<String> raw) {
        Set<String> aliases = new LinkedHashSet<>();
        for (String alias : raw) {
            String name = normalize(alias);
            if (name != null && !name.equals(command)) {
                aliases.add(name);
            }
        }
        return List.copyOf(aliases);
    }

    public static List<String> invalid(List<String> raw) {
        List<String> invalid = new ArrayList<>();
        for (String alias : raw) {
            if (normalize(alias) == null) {
                invalid.add(alias);
            }
        }
        return invalid;
    }

    public static String permission(String raw) {
        if (isNone(raw)) {
            return null;
        }
        return raw.trim();
    }
}
