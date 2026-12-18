package dev.sha256.shaCore.menu.config;

import org.bukkit.event.inventory.ClickType;

import java.util.Locale;

public enum ClickKind {

    ANY("actions", ""),
    LEFT("left-actions", "left"),
    RIGHT("right-actions", "right"),
    SHIFT_LEFT("shift-left-actions", "shift-left"),
    SHIFT_RIGHT("shift-right-actions", "shift-right");

    private final String key;
    private final String tag;

    ClickKind(String key, String tag) {
        this.key = key;
        this.tag = tag;
    }

    public String key() {
        return key;
    }

    public String tag() {
        return tag;
    }

    public static ClickKind fromTag(String tag) {
        String lower = tag.trim().toLowerCase(Locale.ROOT);
        for (ClickKind kind : values()) {
            if (kind != ANY && kind.tag.equals(lower)) {
                return kind;
            }
        }
        return null;
    }

    public static ClickKind of(ClickType click) {
        return switch (click) {
            case LEFT -> LEFT;
            case RIGHT -> RIGHT;
            case SHIFT_LEFT -> SHIFT_LEFT;
            case SHIFT_RIGHT -> SHIFT_RIGHT;
            default -> ANY;
        };
    }
}
