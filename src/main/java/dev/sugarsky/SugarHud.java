package dev.sugarsky;

import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.sounds.SoundEvents;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class SugarHud {
    private static final Deque<Popup> POPUPS = new ArrayDeque<>();
    private static long ticks;

    private static final Pattern PURSE = Pattern.compile(
        "(?:Purse|Coins)[: ]+([0-9,]+(?:\\.[0-9]+)?[kKmMbB]?)", Pattern.CASE_INSENSITIVE);
    private static final Pattern SCORE = Pattern.compile(
        "(?:Team Score|Dungeon Score)[: ]+([0-9]{1,4})", Pattern.CASE_INSENSITIVE);
    private static final Pattern RNG = Pattern.compile(
        "RARE DROP|CRAZY RARE DROP|INSANE DROP|VERY RARE DROP|PET DROP", Pattern.CASE_INSENSITIVE);

    private SugarHud() {}

    public static void register() {
        HudElementRegistry.addLast(SugarSkyClient.id("overlay"),
            (graphics, delta) -> render(graphics, Minecraft.getInstance()));
    }

    public static void tick() {
        ticks++;
        while (!POPUPS.isEmpty() && POPUPS.peekFirst().expiresAt < ticks) {
            POPUPS.removeFirst();
        }
    }

    public static void onMessage(String raw) {
        if (raw == null || raw.isBlank()) return;
        String clean = raw.replaceAll("§.", "");

        Matcher purse = PURSE.matcher(clean);
        if (purse.find()) {
            SugarSkyClient.CONFIG.purseText = purse.group(1);
            SugarSkyClient.CONFIG.save();
        }

        Matcher score = SCORE.matcher(clean);
        if (score.find()) {
            try {
                SugarSkyClient.CONFIG.dungeonScore = Integer.parseInt(score.group(1));
                SugarSkyClient.CONFIG.save();
            } catch (NumberFormatException ignored) {}
        }

        String lower = clean.toLowerCase();
        if (lower.contains("reached level") || lower.contains("level up")
            || lower.contains("is now level") || clean.contains("✧")) {
            SugarSkyClient.CONFIG.skillUps++;
            popup("✧ SKILL LEVEL UP ✧", "Another level — lovely work!", 0xFFFFB6D2);
            SugarSkyClient.CONFIG.save();
        }

        if (RNG.matcher(clean).find() || clean.contains("✯")) {
            SugarSkyClient.CONFIG.rngDrops++;
            popup("✦ RARE DROP ✦", trim(clean, 44), 0xFFFFD477);
            SugarSkyClient.CONFIG.save();
        }

        if ((lower.contains("damage") || clean.contains("❤")) && clean.matches(".*[0-9]{2,}.*")) {
            popup("♡ " + trim(clean, 38), "Combat message", 0xFFFFA6C9);
        }
    }

    private static String trim(String value, int max) {
        return value.length() > max ? value.substring(0, max - 1) + "…" : value;
    }

    private static void popup(String title, String subtitle, int color) {
        if (!SugarSkyClient.CONFIG.popups) return;
        POPUPS.addLast(new Popup(title, subtitle, color, ticks + 65));
        while (POPUPS.size() > 4) POPUPS.removeFirst();

        Minecraft mc = Minecraft.getInstance();
        if (SugarSkyClient.CONFIG.sounds && mc.player != null) {
            mc.player.playSound(SoundEvents.EXPERIENCE_ORB_PICKUP, 0.45f, 1.65f);
        }
    }

    private static void render(net.minecraft.client.gui.GuiGraphicsExtractor g, Minecraft mc) {
        SugarConfig c = SugarSkyClient.CONFIG;
        if (!c.hud || mc.player == null || mc.options.hideGui) return;

        int x = 10;
        int y = 10;
        int accent = c.accent();
        int panelBottom = y + (c.trackers ? 62 : (c.purse ? 34 : 22));

        g.fill(x - 5, y - 5, x + 157, panelBottom, 0xB91A1422);
        g.fill(x - 5, y - 5, x + 157, y - 3, accent);
        g.text(mc.font, "✦ SUGARSKY", x, y, accent, true);
        y += 13;

        if (c.purse) {
            g.text(mc.font, "◈ Purse  " + c.purseText, x, y, 0xFFFFE6EF, true);
            y += 12;
        }

        if (c.trackers) {
            g.text(mc.font, "✧ Dungeon  " + c.dungeonScore, x, y, 0xFFDCCBFF, true);
            y += 12;
            g.text(mc.font, "✦ RNG " + c.rngDrops + "   ♡ Skills " + c.skillUps,
                x, y, 0xFFFFD8E7, true);
        }

        int py = 14;
        int screenWidth = mc.getWindow().getGuiScaledWidth();
        for (Popup popup : POPUPS) {
            int remaining = (int) Math.max(0, Math.min(255, (popup.expiresAt - ticks) * 4));
            int color = (remaining << 24) | (popup.color & 0xFFFFFF);
            g.fill(screenWidth - 202, py - 4, screenWidth - 10, py + 28, 0xC91A1422);
            g.fill(screenWidth - 202, py - 4, screenWidth - 199, py + 28, color);
            g.text(mc.font, popup.title, screenWidth - 192, py, color, true);
            g.text(mc.font, popup.subtitle, screenWidth - 192, py + 12, 0xFFFFEAF1, false);
            py += 36;
        }
    }

    private record Popup(String title, String subtitle, int color, long expiresAt) {}
}
