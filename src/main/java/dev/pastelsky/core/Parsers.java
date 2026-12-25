package dev.pastelsky.core;

import java.util.Locale;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Pure text parsing. No Minecraft imports, so it can be tested on its own. */
public final class Parsers {
    private Parsers() {}

    public record LevelUp(String skill, String from, String to) {}
    public record Drop(String tier, String item) {}

    private static final Pattern CODES = Pattern.compile("§.");
    private static final Pattern LEVEL_UP = Pattern.compile(
            "(?m)^\\s*SKILL LEVEL UP\\s+([A-Za-z]+)\\s+(?:([0-9IVXLC]+)\\s*➜\\s*)?([0-9IVXLC]+)");
    private static final Pattern DROP = Pattern.compile(
            "^\\s*(PRAY TO RNGESUS(?: DROP)?!|INSANE DROP!|CRAZY RARE DROP!|VERY RARE DROP!|RARE DROP!|PET DROP!)\\s+(.+?)\\s*$");
    private static final Pattern MAGIC_FIND = Pattern.compile("\\s*\\(\\+[^()]*(?:Magic Find|✯|Pet Luck|♣)[^()]*\\)\\s*!?$");
    private static final Pattern DAMAGE = Pattern.compile(
            "^[✧✯]?\\d{1,3}(?:,\\d{3})*(?:\\.\\d+)?[kKmMbB]?[✧✯]?[❤♞☄✷⚔+♥]*$|^[✧✯]?\\d+[✧✯]?[❤♞☄✷⚔+♥]*$");
    private static final Pattern RARITY = Pattern.compile(
            "\\b(VERY SPECIAL|SPECIAL|UNCOMMON|COMMON|RARE|EPIC|LEGENDARY|MYTHIC|DIVINE)\\b");

    public static String strip(String s) {
        return s == null ? "" : CODES.matcher(s).replaceAll("");
    }

    public static Optional<LevelUp> levelUp(String message) {
        Matcher m = LEVEL_UP.matcher(strip(message));
        if (!m.find()) return Optional.empty();
        return Optional.of(new LevelUp(m.group(1), m.group(2) == null ? "" : m.group(2), m.group(3)));
    }

    /** Anchored to the start of the line so player chat quoting a drop is ignored. */
    public static Optional<Drop> drop(String message) {
        Matcher m = DROP.matcher(strip(message));
        if (!m.matches()) return Optional.empty();
        String item = m.group(2);
        String previous;
        do {
            previous = item;
            item = MAGIC_FIND.matcher(item).replaceAll("").trim();
        } while (!item.equals(previous));
        if (item.startsWith("(") && item.endsWith(")")) item = item.substring(1, item.length() - 1).trim();
        if (item.isEmpty()) return Optional.empty();
        String tier = m.group(1).replace("!", "").replace(" DROP", "");
        return Optional.of(new Drop(tier.toUpperCase(Locale.ROOT), item));
    }

    public static boolean isDamage(String name) {
        String s = strip(name).trim();
        return !s.isEmpty() && DAMAGE.matcher(s).matches();
    }

    public static boolean isCrit(String name) {
        return name.indexOf('✧') >= 0 || name.indexOf('✯') >= 0;
    }

    /** Returns the rarity named in a tooltip line, or null. */
    public static String rarity(String line) {
        Matcher m = RARITY.matcher(strip(line));
        return m.find() ? m.group(1) : null;
    }
}
