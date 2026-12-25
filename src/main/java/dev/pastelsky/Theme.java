package dev.pastelsky;

import net.minecraft.client.gui.GuiGraphicsExtractor;

/** GUI themes. Colors are ARGB. */
public enum Theme {
    SAKURA(0xE63A2430, 0xFFFFB3C7, 0xFFFFF0F5, 0xFFD9A7B8),
    MINT(0xE61F332E, 0xFFA8F0CF, 0xFFF0FFF8, 0xFF96C4B2),
    LAVENDER(0xE62B2540, 0xFFD1B3FF, 0xFFF6F0FF, 0xFFB0A0D0),
    PEACH(0xE63A2A22, 0xFFFFCBA4, 0xFFFFF6EE, 0xFFD4AD94),
    MIDNIGHT(0xE6141826, 0xFF9CC9FF, 0xFFEAF2FF, 0xFF8894B0);

    public final int panel, accent, text, dim;

    Theme(int panel, int accent, int text, int dim) {
        this.panel = panel;
        this.accent = accent;
        this.text = text;
        this.dim = dim;
    }

    public static Theme current() {
        try {
            return valueOf(Config.get().theme);
        } catch (IllegalArgumentException e) {
            return SAKURA;
        }
    }

    public Theme next() {
        return values()[(ordinal() + 1) % values().length];
    }

    /** A rounded-corner panel with a thin accent bar on top. */
    public void drawPanel(GuiGraphicsExtractor g, int x, int y, int w, int h) {
        g.fill(x + 1, y, x + w - 1, y + h, panel);
        g.fill(x, y + 1, x + 1, y + h - 1, panel);
        g.fill(x + w - 1, y + 1, x + w, y + h - 1, panel);
        g.fill(x + 2, y, x + w - 2, y + 2, accent);
    }
}
