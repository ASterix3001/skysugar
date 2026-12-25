package dev.pastelsky;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

/** Settings menu. Buttons are drawn by hand so the theme covers all of it. */
public class MenuScreen extends Screen {
    private record Entry(Supplier<String> label, Runnable action) {}

    private static final int W = 300, ROW = 20;
    private final List<Entry> entries = new ArrayList<>();

    public MenuScreen() {
        super(Component.literal("Pastel Sky"));
        Config c = Config.get();
        toggle("Damage numbers", () -> c.damage, () -> c.damage = !c.damage);
        toggle("Level-up animation", () -> c.levelUp, () -> c.levelUp = !c.levelUp);
        toggle("Compact purse", () -> c.purse, () -> c.purse = !c.purse);
        toggle("Rarity colors", () -> c.rarity, () -> c.rarity = !c.rarity);
        toggle("Pretty chat", () -> c.chat, () -> c.chat = !c.chat);
        toggle("Dungeon score", () -> c.score, () -> c.score = !c.score);
        toggle("RNG drops", () -> c.drops, () -> c.drops = !c.drops);
        toggle("Sounds", () -> c.sounds, () -> c.sounds = !c.sounds);
        toggle("Paul EZPZ (+10)", () -> c.paul, () -> c.paul = !c.paul);
        entries.add(new Entry(() -> "Volume: " + Math.round(c.volume * 100) + "%",
                () -> c.volume = c.volume >= 1f ? 0.2f : Math.min(1f, c.volume + 0.2f)));
        entries.add(new Entry(() -> "Theme: " + Theme.current().name(), () -> c.theme = Theme.current().next().name()));
        entries.add(new Entry(() -> "Move HUD", () -> this.minecraft.gui.setScreen(new MoveScreen(this))));
    }

    private void toggle(String name, Supplier<Boolean> value, Runnable action) {
        entries.add(new Entry(() -> (value.get() ? "♥ " : "♡ ") + name, action));
    }

    private int left() {
        return (this.width - W) / 2;
    }

    private int top() {
        return Math.max(4, (this.height - (entries.size() + 1) / 2 * ROW - 30) / 2);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
        super.extractRenderState(g, mouseX, mouseY, delta);
        Theme theme = Theme.current();
        int x = left(), y = top();
        theme.drawPanel(g, x - 6, y, W + 12, (entries.size() + 1) / 2 * ROW + 30);
        g.centeredText(this.font, "✿ Pastel Sky ✿", this.width / 2, y + 9, theme.accent);
        for (int i = 0; i < entries.size(); i++) {
            int bx = x + (i % 2) * (W / 2), by = y + 26 + (i / 2) * ROW;
            boolean hover = inside(mouseX, mouseY, bx, by);
            g.fill(bx + 2, by, bx + W / 2 - 2, by + ROW - 2, hover ? 0x60FFFFFF : 0x28FFFFFF);
            g.centeredText(this.font, entries.get(i).label().get(), bx + W / 4, by + 5, hover ? theme.accent : theme.text);
        }
    }

    private boolean inside(double mx, double my, int bx, int by) {
        return mx >= bx + 2 && mx < bx + W / 2 - 2 && my >= by && my < by + ROW - 2;
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        for (int i = 0; i < entries.size(); i++) {
            int bx = left() + (i % 2) * (W / 2), by = top() + 26 + (i / 2) * ROW;
            if (event.button() == 0 && inside(event.x(), event.y(), bx, by)) {
                entries.get(i).action().run();
                Config.save();
                Sounds.click();
                return true;
            }
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
