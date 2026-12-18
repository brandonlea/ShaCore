package dev.sha256.shaCore.util;

import net.md_5.bungee.api.ChatColor;

import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class ColorUtil {

    private static final Pattern HEX = Pattern.compile("&#([A-Fa-f0-9]{6})");

    private ColorUtil() {
    }

    public static String color(String text) {
        if (text == null) {
            return "";
        }

        Matcher matcher = HEX.matcher(text);
        StringBuilder builder = new StringBuilder();
        while (matcher.find()) {
            String hex = ChatColor.of("#" + matcher.group(1)).toString();
            matcher.appendReplacement(builder, Matcher.quoteReplacement(hex));
        }
        matcher.appendTail(builder);

        return ChatColor.translateAlternateColorCodes('&', builder.toString());
    }

    public static List<String> color(List<String> lines) {
        return lines.stream().map(ColorUtil::color).toList();
    }

    public static String strip(String text) {
        return ChatColor.stripColor(color(text));
    }
}
