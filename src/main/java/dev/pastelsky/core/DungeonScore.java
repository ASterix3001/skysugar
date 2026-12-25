package dev.pastelsky.core;

import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Estimated dungeon score from the tab list and sidebar, following the formula on the
 * Hypixel SkyBlock wiki. It is an estimate: it assumes the boss gets killed, and the
 * speed score past the full-marks window is approximated as a straight line.
 */
public final class DungeonScore {
    private static final Pattern FLOOR = Pattern.compile("The Catacombs \\((E|[FM][1-7])\\)");
    private static final Pattern CLEARED = Pattern.compile("Cleared:\\s*(\\d+)%(?:\\s*\\((\\d+)\\))?");
    private static final Pattern TIME = Pattern.compile("Time Elapsed:\\s*(?:(\\d+)h\\s*)?(?:(\\d+)m\\s*)?(\\d+)s");
    private static final Pattern ROOMS = Pattern.compile("Completed Rooms:\\s*(\\d+)");
    private static final Pattern SECRETS = Pattern.compile("Secrets Found:\\s*([\\d.]+)%");
    private static final Pattern CRYPTS = Pattern.compile("Crypts:\\s*(\\d+)");
    private static final Pattern DEATHS = Pattern.compile("(?:Team )?Deaths:\\s*\\(?(\\d+)\\)?");
    private static final Pattern PUZZLE = Pattern.compile("^\\s*[A-Za-z?][A-Za-z? -]*:\\s*\\[([✔✖✦])\\]");

    public String floor = null;
    public int cleared, sidebarScore = -1, seconds, rooms, crypts, deaths, badPuzzles;
    public double secretsPercent;

    public static DungeonScore read(List<String> sidebar, List<String> tab) {
        DungeonScore d = new DungeonScore();
        for (String raw : sidebar) {
            String line = Parsers.strip(raw);
            Matcher m = FLOOR.matcher(line);
            if (m.find()) d.floor = m.group(1);
            m = CLEARED.matcher(line);
            if (m.find()) {
                d.cleared = Integer.parseInt(m.group(1));
                if (m.group(2) != null) d.sidebarScore = Integer.parseInt(m.group(2));
            }
            m = TIME.matcher(line);
            if (m.find()) d.seconds = num(m.group(1)) * 3600 + num(m.group(2)) * 60 + num(m.group(3));
        }
        for (String raw : tab) {
            String line = Parsers.strip(raw);
            Matcher m = ROOMS.matcher(line);
            if (m.find()) d.rooms = Integer.parseInt(m.group(1));
            m = SECRETS.matcher(line);
            if (m.find()) {
                try { d.secretsPercent = Double.parseDouble(m.group(1)); } catch (NumberFormatException ignored) {}
            }
            m = CRYPTS.matcher(line);
            if (m.find()) d.crypts = Integer.parseInt(m.group(1));
            m = DEATHS.matcher(line);
            if (m.find()) d.deaths = Integer.parseInt(m.group(1));
            m = PUZZLE.matcher(line);
            if (m.find() && !m.group(1).equals("✔")) d.badPuzzles++;
        }
        return d;
    }

    private static int num(String s) {
        return s == null ? 0 : Integer.parseInt(s);
    }

    public boolean inDungeon() {
        return floor != null;
    }

    private int floorNumber() {
        return floor == null || floor.equals("E") ? 0 : floor.charAt(1) - '0';
    }

    public double secretRequirement() {
        if (floor != null && floor.startsWith("M")) return 100;
        return switch (floorNumber()) {
            case 1 -> 30;
            case 2 -> 40;
            case 3 -> 50;
            case 4 -> 60;
            case 5 -> 70;
            case 6 -> 85;
            case 7 -> 100;
            default -> 30;
        };
    }

    private double roomRatio() {
        // Total room count is not shown, so the cleared percent stands in for the room ratio.
        return Math.min(1.0, cleared / 100.0);
    }

    public int skill() {
        int value = (int) Math.floor(20 + 80 * roomRatio()) - 10 * badPuzzles - 2 * deaths;
        return Math.max(20, Math.min(100, value));
    }

    public int explore() {
        double secrets = Math.min(1.0, secretsPercent / secretRequirement());
        return (int) Math.floor(60 * roomRatio()) + (int) Math.floor(40 * secrets);
    }

    public int speed() {
        int offset = switch (floorNumber()) {
            case 4, 6 -> 240;
            case 7 -> 360;
            default -> 120;
        };
        int t = seconds - offset;
        if (t < 480) return 100;
        return (int) Math.max(0, Math.round(100.0 * (3940 - t) / (3940 - 480)));
    }

    public int bonus(boolean mimic, boolean paul) {
        int bonus = Math.min(5, crypts);
        if (mimic && floorNumber() >= 6) bonus += 2;
        if (paul) bonus += 10;
        return bonus;
    }

    public int total(boolean mimic, boolean paul) {
        return skill() + explore() + speed() + bonus(mimic, paul);
    }

    public static String rank(int score) {
        if (score >= 300) return "S+";
        if (score >= 270) return "S";
        if (score >= 230) return "A";
        if (score >= 160) return "B";
        if (score >= 100) return "C";
        return "D";
    }
}
