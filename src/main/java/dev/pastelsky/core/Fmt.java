package dev.pastelsky.core;

import java.util.Locale;
import java.util.OptionalLong;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class Fmt {
    private Fmt() {}

    private static final Pattern PURSE = Pattern.compile("(?:Purse|Piggy):\\s*([\\d,]+)");

    /** 1234 -> 1.23k, 1500000 -> 1.5M. Truncates, so it never shows more than you have. */
    public static String compact(long n) {
        long abs = Math.abs(n);
        String sign = n < 0 ? "-" : "";
        if (abs < 1_000) return sign + abs;
        long unit = abs >= 1_000_000_000L ? 1_000_000_000L : abs >= 1_000_000L ? 1_000_000L : 1_000L;
        String suffix = unit == 1_000_000_000L ? "B" : unit == 1_000_000L ? "M" : "k";
        long hundredths = abs / (unit / 100);
        String number = String.format(Locale.ROOT, "%d.%02d", hundredths / 100, hundredths % 100);
        number = number.replaceAll("0+$", "").replaceAll("\\.$", "");
        return sign + number + suffix;
    }

    public static OptionalLong purse(String sidebarLine) {
        Matcher m = PURSE.matcher(Parsers.strip(sidebarLine));
        if (!m.find()) return OptionalLong.empty();
        try {
            return OptionalLong.of(Long.parseLong(m.group(1).replace(",", "")));
        } catch (NumberFormatException e) {
            return OptionalLong.empty();
        }
    }

    /** Parses "#FFAACC" or "ffaacc"; returns -1 when invalid. */
    public static int hex(String s) {
        String h = s.startsWith("#") ? s.substring(1) : s;
        if (!h.matches("[0-9a-fA-F]{6}")) return -1;
        return Integer.parseInt(h, 16);
    }
}
