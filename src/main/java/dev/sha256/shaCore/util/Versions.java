package dev.sha256.shaCore.util;

public final class Versions {

    private Versions() {
    }

    public static int compare(String first, String second) {
        int[] a = parse(first);
        int[] b = parse(second);
        for (int i = 0; i < Math.max(a.length, b.length); i++) {
            int x = i < a.length ? a[i] : 0;
            int y = i < b.length ? b[i] : 0;
            if (x != y) {
                return Integer.compare(x, y);
            }
        }
        return 0;
    }

    public static boolean isAtLeast(String version, String minimum) {
        return compare(version, minimum) >= 0;
    }

    private static int[] parse(String version) {
        String clean = version.trim().replaceFirst("^[vV]", "");
        int cut = clean.indexOf('-');
        if (cut >= 0) {
            clean = clean.substring(0, cut);
        }
        String[] parts = clean.split("\\.");
        int[] numbers = new int[parts.length];
        for (int i = 0; i < parts.length; i++) {
            String digits = parts[i].replaceAll("\\D.*", "");
            numbers[i] = digits.isEmpty() ? 0 : Integer.parseInt(digits);
        }
        return numbers;
    }
}
