package dev.sha256.shaCore.menu.requirement;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class Comparison {

    private static final Pattern FORMAT = Pattern.compile("^(.*?)\\s*(>=|<=|!=|==|=|>|<)\\s*(.*)$");

    private Comparison() {
    }

    public static boolean isValid(String text) {
        return FORMAT.matcher(text).matches();
    }

    public static boolean test(String text) {
        Matcher matcher = FORMAT.matcher(text);
        if (!matcher.matches()) {
            return false;
        }
        String left = matcher.group(1).trim();
        String operator = matcher.group(2);
        String right = matcher.group(3).trim();

        Double first = number(left);
        Double second = number(right);
        if (first == null || second == null) {
            return switch (operator) {
                case "=", "==" -> left.equalsIgnoreCase(right);
                case "!=" -> !left.equalsIgnoreCase(right);
                default -> false;
            };
        }

        int result = first.compareTo(second);
        return switch (operator) {
            case ">=" -> result >= 0;
            case "<=" -> result <= 0;
            case ">" -> result > 0;
            case "<" -> result < 0;
            case "!=" -> result != 0;
            default -> result == 0;
        };
    }

    private static Double number(String text) {
        try {
            double value = Double.parseDouble(text.replace(",", ""));
            return Double.isFinite(value) ? value + 0.0 : null;
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
