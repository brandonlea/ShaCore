package dev.sha256.shaCore.menu.config;

import dev.sha256.shaCore.item.ItemEdits;
import dev.sha256.shaCore.menu.requirement.RequirementLine;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.List;
import java.util.Locale;
import java.util.function.UnaryOperator;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

record ItemPlaceholders(String name, int amount, String price) {

    private static final Pattern TOKEN = Pattern.compile("%item_(name|amount|price)%", Pattern.CASE_INSENSITIVE);

    List<String> apply(List<String> lines) {
        return lines.stream().map(this::apply).toList();
    }

    private String apply(String text) {
        return TOKEN.matcher(text).replaceAll(match -> Matcher.quoteReplacement(
                switch (match.group(1).toLowerCase(Locale.ROOT)) {
                    case "name" -> name;
                    case "amount" -> String.valueOf(amount);
                    default -> price;
                }));
    }

    static String nameOf(ItemStack item) {
        ItemMeta meta = item.getItemMeta();
        return meta != null && meta.hasDisplayName()
                ? meta.getDisplayName()
                : ItemEdits.prettyName(item.getType().getKey().getKey());
    }

    static double price(List<String> requirements, List<String> actions, UnaryOperator<String> placeholders) {
        return Stream.concat(requirements.stream(), actions.stream())
                .map(RequirementLine::parse)
                .filter(line -> line.name().equals("pay"))
                .mapToDouble(line -> amount(placeholders.apply(line.value())))
                .sum();
    }

    private static double amount(String value) {
        try {
            double amount = Double.parseDouble(value);
            return amount >= 0 && Double.isFinite(amount) ? amount : 0;
        } catch (NumberFormatException e) {
            return 0;
        }
    }
}
