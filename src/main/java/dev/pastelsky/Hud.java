package dev.pastelsky;

import dev.pastelsky.core.DungeonScore;
import dev.pastelsky.core.Fmt;
import dev.pastelsky.core.Parsers;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;

import java.util.ArrayList;
import java.util.List;

public final class Hud {
    private Hud() {}

    private static Parsers.LevelUp levelUp;
    private static long levelUpStart;
    private static final long LEVEL_UP_MS = 4000;

    public static void showLevelUp(Parsers.LevelUp up) {
        levelUp = up;
        levelUpStart = System.currentTimeMillis();
    }

    public static void draw(GuiGraphicsExtractor g) {
        Config c = Config.get();
        // Level-up also draws outside SkyBlock so /pastel test works anywhere.
        if (c.levelUp) drawLevelUp(g);
        if (!GameState.skyblock) return;
        if (c.purse && GameState.purse >= 0) drawPanel(g, c.purseX, c.purseY, purseLines());
        if (c.score && GameState.dungeon.inDungeon()) drawPanel(g, c.scoreX, c.scoreY, scoreLines());
        if (c.drops && !c.recentDrops.isEmpty()) drawPanel(g, c.dropsX, c.dropsY, dropLines());
    }

    public static List<String> purseLines() {
        long purse = Math.max(0, GameState.purse);
        String line = "✿ " + Fmt.compact(purse);
        if (System.currentTimeMillis() - GameState.purseChangedAt < 3000 && GameState.purseChange != 0) {
            line += (GameState.purseChange > 0 ? " +" : " ") + Fmt.compact(GameState.purseChange);
        }
        return List.of(line);
    }

    public static List<String> scoreLines() {
        DungeonScore d = GameState.dungeon;
        if (!d.inDungeon()) return List.of("★ Score 0 (D)", "Dungeon tracker");
        boolean paul = Config.get().paul;
        int total = d.total(GameState.mimic, paul);
        List<String> lines = new ArrayList<>();
        lines.add("★ Est. " + total + " (" + DungeonScore.rank(total) + ")  " + d.floor);
        lines.add("Skill " + d.skill() + "  Explore " + d.explore());
        lines.add("Speed " + d.speed() + "  Bonus " + d.bonus(GameState.mimic, paul));
        lines.add("Secrets " + d.secretsPercent + "/" + (int) d.secretRequirement() + "%  Crypts " + d.crypts);
        if (d.sidebarScore >= 0) lines.add("Sidebar score " + d.sidebarScore);
        return lines;
    }

    public static List<String> dropLines() {
        Config c = Config.get();
        List<String> lines = new ArrayList<>();
        lines.add("❀ RNG drops");
        for (String key : c.recentDrops) {
            lines.add(key + " ×" + c.dropCounts.getOrDefault(key, 1));
        }
        if (lines.size() == 1) lines.add("none yet");
        return lines;
    }

    public static int width(List<String> lines) {
        Font font = Minecraft.getInstance().font;
        int width = 0;
        for (String line : lines) width = Math.max(width, font.width(line));
        return width + 10;
    }

    public static int height(List<String> lines) {
        return lines.size() * 10 + 7;
    }

    public static void drawPanel(GuiGraphicsExtractor g, int x, int y, List<String> lines) {
        Theme theme = Theme.current();
        Font font = Minecraft.getInstance().font;
        // Keep panels on screen after a resolution or GUI scale change.
        x = Math.max(0, Math.min(x, g.guiWidth() - width(lines)));
        y = Math.max(0, Math.min(y, g.guiHeight() - height(lines)));
        theme.drawPanel(g, x, y, width(lines), height(lines));
        for (int i = 0; i < lines.size(); i++) {
            g.text(font, lines.get(i), x + 5, y + 5 + i * 10, i == 0 ? theme.accent : theme.text, true);
        }
    }

    private static void drawLevelUp(GuiGraphicsExtractor g) {
        if (levelUp == null) return;
        long age = System.currentTimeMillis() - levelUpStart;
        if (age > LEVEL_UP_MS) {
            levelUp = null;
            return;
        }
        float t = age / 400f;
        // Ease-out-back: overshoots a little, then settles.
        float pop = t >= 1 ? 1 : 1 + 2.7f * (float) Math.pow(t - 1, 3) + 1.7f * (float) Math.pow(t - 1, 2);
        float scale = Math.max(0.05f, pop);
        float bob = (float) Math.sin(age / 180.0) * 2f;
        float lift = age > LEVEL_UP_MS - 500 ? (age - (LEVEL_UP_MS - 500)) / 500f : 0;

        Theme theme = Theme.current();
        Font font = Minecraft.getInstance().font;
        String title = "✿ " + levelUp.skill() + " level up! ✿";
        String detail = levelUp.from().isEmpty() ? "now " + levelUp.to() : levelUp.from() + " ➜ " + levelUp.to();
        int width = Math.max(font.width(title), font.width(detail)) + 24;

        float cx = g.guiWidth() / 2f;
        float cy = g.guiHeight() / 4f + bob - lift * lift * g.guiHeight() / 2f;

        // Sparkles orbit outward from the banner.
        String[] glyphs = {"★", "♡", "✦", "❀"};
        List<Integer> colors = Config.get().damageColors;
        for (int i = 0; i < 14; i++) {
            double angle = i * Math.PI * 2 / 14 + age / 900.0;
            double radius = Math.min(1.0, age / 700.0) * (width / 2.0 + 14 + (i % 3) * 7);
            int px = (int) (cx + Math.cos(angle) * radius);
            int py = (int) (cy + Math.sin(angle) * radius * 0.45);
            g.centeredText(font, glyphs[i % glyphs.length], px, py - 4, 0xFF000000 | colors.get(i % colors.size()));
        }

        g.pose().pushMatrix();
        g.pose().translate(cx, cy);
        g.pose().scale(scale, scale);
        theme.drawPanel(g, -width / 2, -16, width, 32);
        g.centeredText(font, title, 0, -10, theme.accent);
        g.centeredText(font, detail, 0, 3, theme.text);
        g.pose().popMatrix();
    }
}
