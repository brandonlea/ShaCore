package dev.sha256.shaCore.menu.config;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

public final class ClickActions {

    private static final ClickActions EMPTY = new ClickActions(new EnumMap<>(ClickKind.class));

    private final Map<ClickKind, List<String>> actions;

    private ClickActions(Map<ClickKind, List<String>> actions) {
        this.actions = actions;
    }

    public static ClickActions empty() {
        return EMPTY;
    }

    public static ClickActions of(Map<ClickKind, List<String>> actions) {
        Map<ClickKind, List<String>> copy = new EnumMap<>(ClickKind.class);
        actions.forEach((kind, list) -> {
            if (!list.isEmpty()) {
                copy.put(kind, List.copyOf(list));
            }
        });
        return new ClickActions(copy);
    }

    public static List<String> split(String text) {
        if (text == null || text.isBlank() || text.trim().equalsIgnoreCase("none")) {
            return List.of();
        }
        return Arrays.stream(text.split(";"))
                .map(String::trim)
                .filter(action -> !action.isEmpty())
                .toList();
    }

    public static ClickActions parse(String text) {
        Map<ClickKind, List<String>> parsed = new EnumMap<>(ClickKind.class);
        for (String token : split(text)) {
            ClickKind kind = ClickKind.ANY;
            String action = token;
            if (token.startsWith("[")) {
                int end = token.indexOf(']');
                if (end < 0) {
                    throw new IllegalArgumentException(token);
                }
                kind = ClickKind.fromTag(token.substring(1, end));
                if (kind == null) {
                    throw new IllegalArgumentException(token.substring(1, end));
                }
                action = token.substring(end + 1).trim();
            }
            if (!action.isEmpty()) {
                parsed.computeIfAbsent(kind, k -> new ArrayList<>()).add(action);
            }
        }
        return of(parsed);
    }

    public List<String> get(ClickKind kind) {
        return actions.getOrDefault(kind, List.of());
    }

    public List<String> forClick(ClickKind kind) {
        List<String> specific = get(kind);
        return specific.isEmpty() ? get(ClickKind.ANY) : specific;
    }

    public boolean isEmpty() {
        return actions.isEmpty();
    }

    public Map<ClickKind, List<String>> asMap() {
        return Collections.unmodifiableMap(actions);
    }

    public String format() {
        if (actions.isEmpty()) {
            return "none";
        }
        List<String> parts = new ArrayList<>();
        for (ClickKind kind : ClickKind.values()) {
            for (String action : get(kind)) {
                parts.add(kind == ClickKind.ANY ? action : "[" + kind.tag() + "] " + action);
            }
        }
        return String.join("; ", parts);
    }
}
