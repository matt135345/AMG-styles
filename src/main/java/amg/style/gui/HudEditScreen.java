package amg.style.gui;

import amg.style.config.Settings;
import amg.style.hud.HudManager;
import amg.style.render.Ui;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

/** Editor: HUD-Elemente mit der Maus an die gewuenschte Stelle ziehen. */
public final class HudEditScreen extends Screen {
    private final Screen parent;
    private int dragId = -1, offX, offY;

    public HudEditScreen(Screen parent) {
        super(Component.literal("HUD bearbeiten"));
        this.parent = parent;
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mx, int my, float delta) {
        super.extractRenderState(g, mx, my, delta);
        Ui.alpha = 1f;
        g.fill(0, 0, width, 24, 0xCC000000);
        Ui.textC(g, font, "HUD bearbeiten · Elemente ziehen · Esc = fertig", width / 2, 8, Ui.GOLD_L);
        String reset = "Positionen zurücksetzen";
        int rw = Ui.pillW(font, reset);
        Ui.button(g, font, reset, width - rw - 8, 4, rw, 16, mx, my, false);
        boolean any = false;
        for (int i = 0; i < 4; i++) {
            if (!Settings.hudOn[i]) continue;
            any = true;
            int w = HudManager.previewWidth(font, i), h = HudManager.previewHeight(i);
            Settings.hudX[i] = Math.max(0, Math.min(width - w, Settings.hudX[i]));
            Settings.hudY[i] = Math.max(26, Math.min(height - h, Settings.hudY[i]));
            int x = Settings.hudX[i], y = Settings.hudY[i];
            HudManager.drawPreview(g, font, i, x, y);
            boolean hov = Ui.in(mx, my, x, y, w, h) || dragId == i;
            Ui.border(g, x - 1, y - 1, w + 2, h + 2, hov ? Ui.GOLD_L : 0xFF6A6A76);
        }
        if (!any) Ui.textC(g, font, "Kein HUD-Modul eingeschaltet. Schalte erst unter HUD ein Modul ein.", width / 2, height / 2, Ui.GRAY);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent e, boolean dbl) {
        double mx = e.x(), my = e.y();
        String reset = "Positionen zurücksetzen";
        int rw = Ui.pillW(font, reset);
        if (Ui.in(mx, my, width - rw - 8, 4, rw, 16)) {
            Settings.resetHudPositions();
            Settings.save();
            return true;
        }
        for (int i = 3; i >= 0; i--) {
            if (!Settings.hudOn[i]) continue;
            int w = HudManager.previewWidth(font, i), h = HudManager.previewHeight(i);
            if (Ui.in(mx, my, Settings.hudX[i], Settings.hudY[i], w, h)) {
                dragId = i;
                offX = (int) mx - Settings.hudX[i];
                offY = (int) my - Settings.hudY[i];
                return true;
            }
        }
        return super.mouseClicked(e, dbl);
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent e, double dx, double dy) {
        if (dragId >= 0) {
            Settings.hudX[dragId] = (int) e.x() - offX;
            Settings.hudY[dragId] = (int) e.y() - offY;
            return true;
        }
        return super.mouseDragged(e, dx, dy);
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent e) {
        if (dragId >= 0) {
            dragId = -1;
            Settings.save();
        }
        return super.mouseReleased(e);
    }

    @Override
    public void onClose() {
        Settings.save();
        Minecraft.getInstance().gui.setScreen(parent);
    }
}
