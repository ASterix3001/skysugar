package dev.pastelsky;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

import java.util.List;

/** Drag the three HUD panels around. */
public class MoveScreen extends Screen {
    private final Screen parent;
    private int dragging = -1;
    private int grabX, grabY;

    public MoveScreen(Screen parent) {
        super(Component.literal("Move HUD"));
        this.parent = parent;
    }

    private List<String> lines(int panel) {
        return panel == 0 ? Hud.purseLines() : panel == 1 ? Hud.scoreLines() : Hud.dropLines();
    }

    private int[] position(int panel) {
        Config c = Config.get();
        return panel == 0 ? new int[]{c.purseX, c.purseY}
                : panel == 1 ? new int[]{c.scoreX, c.scoreY} : new int[]{c.dropsX, c.dropsY};
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
        super.extractRenderState(g, mouseX, mouseY, delta);
        g.centeredText(this.font, "Drag a panel, then press Esc", this.width / 2, this.height - 20, Theme.current().accent);
        for (int i = 0; i < 3; i++) Hud.drawPanel(g, position(i)[0], position(i)[1], lines(i));
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        for (int i = 2; i >= 0; i--) {
            int[] p = position(i);
            if (event.x() >= p[0] && event.x() < p[0] + Hud.width(lines(i))
                    && event.y() >= p[1] && event.y() < p[1] + Hud.height(lines(i))) {
                dragging = i;
                grabX = (int) event.x() - p[0];
                grabY = (int) event.y() - p[1];
                return true;
            }
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent event, double dx, double dy) {
        if (dragging < 0) return super.mouseDragged(event, dx, dy);
        int x = Math.max(0, Math.min(this.width - Hud.width(lines(dragging)), (int) event.x() - grabX));
        int y = Math.max(0, Math.min(this.height - Hud.height(lines(dragging)), (int) event.y() - grabY));
        Config c = Config.get();
        if (dragging == 0) { c.purseX = x; c.purseY = y; }
        else if (dragging == 1) { c.scoreX = x; c.scoreY = y; }
        else { c.dropsX = x; c.dropsY = y; }
        return true;
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        dragging = -1;
        Config.save();
        return super.mouseReleased(event);
    }

    @Override
    public void onClose() {
        Config.save();
        this.minecraft.gui.setScreen(parent);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
