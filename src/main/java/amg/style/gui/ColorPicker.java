package amg.style.gui;

import amg.style.render.Ui;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;

/** Farbwaehler: Sattigung/Helligkeit-Feld + Farbtonleiste (in grobem Raster, guenstig zu zeichnen). */
public final class ColorPicker {
    private static final int COLS = 24, ROWS = 14, HUE_STEPS = 36;
    private float hue, sat = 1f, val = 1f;
    private int drag; // 0 keiner, 1 Feld, 2 Farbton
    private int x, y, w, h;

    public int rgb() {
        return 0xFF000000 | (java.awt.Color.HSBtoRGB(hue, sat, val) & 0xFFFFFF);
    }

    public void set(int argb) {
        float[] hsv = java.awt.Color.RGBtoHSB((argb >> 16) & 255, (argb >> 8) & 255, argb & 255, null);
        hue = hsv[0];
        sat = hsv[1];
        val = hsv[2];
    }

    /** @param w gesamte Breite; Feld = w - 60, rechts Farbton und Vorschau */
    public void draw(GuiGraphicsExtractor g, Font f, int x, int y, int w, int h) {
        this.x = x;
        this.y = y;
        this.w = w;
        this.h = h;
        int fw = fieldW();
        for (int r = 0; r < ROWS; r++) {
            int y1 = y + h * r / ROWS, y2 = y + h * (r + 1) / ROWS;
            float v = 1f - r / (float) (ROWS - 1);
            for (int c = 0; c < COLS; c++) {
                int x1 = x + fw * c / COLS, x2 = x + fw * (c + 1) / COLS;
                float s = c / (float) (COLS - 1);
                Ui.rect(g, x1, y1, x2 - x1, y2 - y1, 0xFF000000 | (java.awt.Color.HSBtoRGB(hue, s, v) & 0xFFFFFF));
            }
        }
        Ui.border(g, x, y, fw, h, 0xFF8A8A94);
        int cx = x + Math.round(sat * (fw - 1)), cy = y + Math.round((1f - val) * (h - 1));
        Ui.border(g, cx - 3, cy - 3, 7, 7, 0xFFFFFFFF);
        // Farbton
        int hx = x + fw + 10;
        for (int i = 0; i < HUE_STEPS; i++) {
            int y1 = y + h * i / HUE_STEPS, y2 = y + h * (i + 1) / HUE_STEPS;
            Ui.rect(g, hx, y1, 14, y2 - y1, 0xFF000000 | (java.awt.Color.HSBtoRGB(i / (float) HUE_STEPS, 1f, 1f) & 0xFFFFFF));
        }
        Ui.border(g, hx, y, 14, h, 0xFF8A8A94);
        int my = y + Math.round(hue * (h - 1));
        Ui.rect(g, hx - 2, my - 1, 18, 3, 0xFFFFFFFF);
        // Vorschau + Hex
        int px = hx + 24;
        Ui.rect(g, px, y, w - (px - x), 22, rgb());
        Ui.border(g, px, y, w - (px - x), 22, 0xFF8A8A94);
        String hex = String.format("#%06X", rgb() & 0xFFFFFF);
        Ui.text(g, f, hex, px, y + 28, Ui.GRAY);
    }

    private int fieldW() {
        return w - 60 - 10;
    }

    public boolean click(double mx, double my) {
        if (Ui.in(mx, my, x, y, fieldW(), h)) {
            drag = 1;
            drag(mx, my);
            return true;
        }
        if (Ui.in(mx, my, x + fieldW() + 10, y, 14, h)) {
            drag = 2;
            drag(mx, my);
            return true;
        }
        return false;
    }

    public void drag(double mx, double my) {
        if (drag == 1) {
            sat = (float) Math.max(0, Math.min(1, (mx - x) / (fieldW() - 1.0)));
            val = 1f - (float) Math.max(0, Math.min(1, (my - y) / (h - 1.0)));
        } else if (drag == 2) {
            hue = (float) Math.max(0, Math.min(0.999, (my - y) / (h - 1.0)));
        }
    }

    public boolean release() {
        boolean was = drag != 0;
        drag = 0;
        return was;
    }

    public boolean dragging() {
        return drag != 0;
    }
}
