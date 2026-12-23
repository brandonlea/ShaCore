package dev.sha256.shaCore.util;

import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class Durations {

    private static final Pattern FORMAT = Pattern.compile("(\\d{1,8}[smhd]?)+");
    private static final Pattern PART = Pattern.compile("(\\d{1,8})([smhd]?)");
    private static final long[] SECONDS = {86400, 3600, 60, 1};
    private static final String[] UNITS = {"d", "h", "m", "s"};

    private Durations() {
    }

    public static long parseSeconds(String text) {
        String input = text.toLowerCase(Locale.ROOT).replace(" ", "");
        if (input.equals("none")) {
            return 0;
        }
        if (!FORMAT.matcher(input).matches()) {
            return -1;
        }
        long total = 0;
        Matcher matcher = PART.matcher(input);
        while (matcher.find()) {
            total += Long.parseLong(matcher.group(1)) * switch (matcher.group(2)) {
                case "d" -> 86400;
                case "h" -> 3600;
                case "m" -> 60;
                default -> 1;
            };
        }
        return total;
    }

    public static String format(long seconds) {
        if (seconds <= 0) {
            return "none";
        }
        StringBuilder text = new StringBuilder();
        long left = seconds;
        for (int i = 0; i < SECONDS.length; i++) {
            long amount = left / SECONDS[i];
            left %= SECONDS[i];
            if (amount > 0) {
                text.append(text.isEmpty() ? "" : " ").append(amount).append(UNITS[i]);
            }
        }
        return text.toString();
    }
}
