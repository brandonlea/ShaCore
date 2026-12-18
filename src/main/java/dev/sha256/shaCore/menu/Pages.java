package dev.sha256.shaCore.menu;

import java.util.List;

public final class Pages {

    private Pages() {
    }

    public static int count(int entries, int perPage) {
        if (perPage <= 0) {
            return 1;
        }
        return Math.max(1, (entries + perPage - 1) / perPage);
    }

    public static int clamp(int page, int pageCount) {
        return Math.max(0, Math.min(page, pageCount - 1));
    }

    public static <T> List<T> slice(List<T> entries, int page, int perPage) {
        int from = Math.min(entries.size(), page * perPage);
        int to = Math.min(entries.size(), from + perPage);
        return entries.subList(from, to);
    }
}
