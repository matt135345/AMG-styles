package amg.style.render;

import amg.style.config.Settings;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;

import java.util.ArrayList;
import java.util.List;

/** Kleine Zeichenhelfer. Nutzen nur fill/text, damit das GUI wenig FPS kostet. */
public final class Ui {
    public static float alpha = 1f;

    public static final int GOLD = 0xFFFFB800, GOLD_L = 0xFFFFD34D, GOLD_D = 0xFF8A5A0A;
    public static final int WHITE = 0xFFFFFFFF, GRAY = 0xFFA6A6B2, DIM = 0xFF6A6A76;
    public static final int GREEN = 0xFF3DDC97, RED = 0xFFE5484D, BLACK = 0xFF000000;
    public static final int TILE = 0x66000000, TILE_HOVER = 0x88301E08, LINE = 0xFF3A2A0A;

    /** Eckfarben (oben links, oben rechts, unten links, unten rechts) je GUI-Stil Neu / Pur / Clean. */
    public static final int[][] STYLES = {
            {0xFF2A1048, 0xFF4A2A10, 0xFF0A0A0E, 0xFFB57A0C},
            {0xFF241046, 0xFF3A1A66, 0xFF08080C, 0xFF5A2A94},
            {0xFF1C1C22, 0xFF24242A, 0xFF0C0C10, 0xFF181820}
    };

    private Ui() {}

    public static int a(int c) {
        if (alpha >= 0.999f) return c;
        int al = (int) (((c >>> 24) & 255) * alpha);
        return (al << 24) | (c & 0xFFFFFF);
    }

    public static int lerp(int c1, int c2, float t) {
        int r = 0;
        for (int s = 24; s >= 0; s -= 8) {
            int ca = (c1 >>> s) & 255, cb = (c2 >>> s) & 255;
            r |= (Math.round(ca + (cb - ca) * t) & 255) << s;
        }
        return r;
    }

    public static void rect(GuiGraphicsExtractor g, int x, int y, int w, int h, int c) {
        g.fill(x, y, x + w, y + h, a(c));
    }

    /** Rechteck mit abgeschnittenen Ecken (leicht abgerundet). */
    public static void rrect(GuiGraphicsExtractor g, int x, int y, int w, int h, int c) {
        if (w < 4 || h < 4) {
            rect(g, x, y, w, h, c);
            return;
        }
        rect(g, x + 1, y, w - 2, h, c);
        rect(g, x, y + 1, 1, h - 2, c);
        rect(g, x + w - 1, y + 1, 1, h - 2, c);
    }

    public static void border(GuiGraphicsExtractor g, int x, int y, int w, int h, int c) {
        rect(g, x + 1, y, w - 2, 1, c);
        rect(g, x + 1, y + h - 1, w - 2, 1, c);
        rect(g, x, y + 1, 1, h - 2, c);
        rect(g, x + w - 1, y + 1, 1, h - 2, c);
    }

    public static void text(GuiGraphicsExtractor g, Font f, String s, int x, int y, int c) {
        g.text(f, s, x, y, a(c), true);
    }

    public static void textC(GuiGraphicsExtractor g, Font f, String s, int cx, int y, int c) {
        g.text(f, s, cx - f.width(s) / 2, y, a(c), true);
    }

    public static void textR(GuiGraphicsExtractor g, Font f, String s, int rx, int y, int c) {
        g.text(f, s, rx - f.width(s), y, a(c), true);
    }

    public static void gradH(GuiGraphicsExtractor g, int x, int y, int w, int h, int left, int right, int steps) {
        for (int i = 0; i < steps; i++) {
            int x1 = x + w * i / steps, x2 = x + w * (i + 1) / steps;
            g.fill(x1, y, x2, y + h, a(lerp(left, right, i / (float) Math.max(1, steps - 1))));
        }
    }

    /** Flaeche mit Verlauf aus vier Eckfarben (bilinear), in grobem Raster. */
    public static void grad4(GuiGraphicsExtractor g, int x, int y, int w, int h, int[] c, int cols, int rows) {
        for (int r = 0; r < rows; r++) {
            float v = (r + 0.5f) / rows;
            int y1 = y + h * r / rows, y2 = y + h * (r + 1) / rows;
            int left = lerp(c[0], c[2], v), right = lerp(c[1], c[3], v);
            for (int k = 0; k < cols; k++) {
                float u = (k + 0.5f) / cols;
                int x1 = x + w * k / cols, x2 = x + w * (k + 1) / cols;
                g.fill(x1, y1, x2, y2, a(lerp(left, right, u)));
            }
        }
    }

    public static int[] style() {
        return STYLES[Math.max(0, Math.min(2, Settings.guiStyle))];
    }

    public static boolean in(double mx, double my, int x, int y, int w, int h) {
        return mx >= x && mx < x + w && my >= y && my < y + h;
    }

    public static String fit(Font f, String s, int maxW) {
        if (f.width(s) <= maxW) return s;
        String e = "...";
        int n = s.length();
        while (n > 1 && f.width(s.substring(0, n) + e) > maxW) n--;
        return s.substring(0, n) + e;
    }

    public static List<String> wrap(Font f, String s, int maxW) {
        List<String> out = new ArrayList<>();
        StringBuilder line = new StringBuilder();
        for (String word : s.split(" ")) {
            String t = line.length() == 0 ? word : line + " " + word;
            if (f.width(t) > maxW && line.length() > 0) {
                out.add(line.toString());
                line.setLength(0);
                line.append(word);
            } else {
                line.setLength(0);
                line.append(t);
            }
        }
        if (line.length() > 0) out.add(line.toString());
        return out;
    }

    /** Kleiner Button; liefert true, wenn die Maus darueber ist. */
    public static boolean button(GuiGraphicsExtractor g, Font f, String label, int x, int y, int w, int h,
                                 double mx, double my, boolean highlight) {
        boolean hov = in(mx, my, x, y, w, h);
        rrect(g, x, y, w, h, highlight ? (hov ? GOLD_L : GOLD) : (hov ? 0xAA3A2A10 : 0xAA000000));
        border(g, x, y, w, h, highlight ? GOLD : (hov ? GOLD : 0xFF5A5A66));
        textC(g, f, label, x + w / 2, y + (h - 8) / 2, highlight ? BLACK : WHITE);
        return hov;
    }

    public static int pillW(Font f, String s) {
        return f.width(s) + 16;
    }
}
