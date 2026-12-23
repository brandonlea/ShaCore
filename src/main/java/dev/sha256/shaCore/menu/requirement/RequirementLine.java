package dev.sha256.shaCore.menu.requirement;

import java.util.Locale;

public record RequirementLine(String name, String value, String label) {

    public static RequirementLine parse(String text) {
        int split = text.lastIndexOf(" | ");
        String label = split < 0 ? null : text.substring(split + 3).trim();
        String requirement = split < 0 ? text : text.substring(0, split);

        String[] parts = requirement.split(":", 2);
        return new RequirementLine(parts[0].trim().toLowerCase(Locale.ROOT),
                parts.length > 1 ? parts[1].trim() : "",
                label == null || label.isEmpty() ? null : label);
    }
}
