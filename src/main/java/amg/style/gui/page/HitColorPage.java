package amg.style.gui.page;

import amg.style.config.Settings;
import amg.style.gui.ColorPicker;
import amg.style.render.Ui;
import amg.style.visual.HitColor;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;

/** Hit-Color-Menue (Screenshot 2): 12 Farben, Ruestungs-Vorschau, Farbwaehler fuer eigene Farben. */
public final class HitColorPage implements Page {
    private static final int[] COLORS = {
            0xFFFF2020, 0xFFFFFFFF, 0xFF9B59FF, 0xFFFF5FC8, 0xFF3C7BFF, 0xFF22D6D6,
            0xFF2EE06A, 0xFFFFE040, 0xFFFF9A2A, 0xFF990F1A, 0xFF141414, 0};
    private static final String[] NAMES = {"Rot", "Weiß", "Lila", "Pink", "Blau", "Cyan",
            "Grün", "Gelb", "Orange", "Dunkelrot", "Schwarz", "Eigene Farbe"};

    private int x, y, w, h;
    private boolean armor = true;
    private final ColorPicker picker = new ColorPicker();
    private boolean strengthDrag;

    @Override
    public void onShow() {
        if (Settings.hitIndex == 11) picker.set(Settings.hitColor);
    }

    @Override
    public void bounds(int x, int y, int w, int h) {
        this.x = x;
        this.y = y;
        this.w = w;
        this.h = h;
    }

    private int rightW() {
        return w >= 520 ? 190 : 0;
    }

    private int leftW() {
        return w - (rightW() > 0 ? rightW() + 12 : 0);
    }

    private int tile() {
        return Math.max(32, Math.min(70, (leftW() - 5 * 10) / 6));
    }

    private int gridY() {
        return y + 50;
    }

    private int sliderY() {
        return gridY() + 2 * (tile() + 10) + 6;
    }

    private int pickerY() {
        return sliderY() + 34;
    }

    @Override
    public void render(GuiGraphicsExtractor g, Font f, int mx, int my) {
        Ui.text(g, f, "Hit Color", x, y + 2, Ui.WHITE);
        String chip = "12 Farben";
        int cx = x + f.width("Hit Color") + 12;
        Ui.rrect(g, cx, y, f.width(chip) + 12, 14, 0x66000000);
        Ui.border(g, cx, y, f.width(chip) + 12, 14, 0xFF6A6A76);
        Ui.text(g, f, chip, cx + 6, y + 3, Ui.GRAY);
        if (leftW() > 380) Ui.textR(g, f, "Klick = sofort aktiv", x + leftW(), y + 3, Ui.DIM);

        // Vorschau-Umschalter
        Ui.text(g, f, "Vorschau", x, y + 27, Ui.GRAY);
        int bx = x + f.width("Vorschau") + 10;
        String[] labels = {"Ohne Rüstung", "Mit Rüstung"};
        for (int i = 0; i < 2; i++) {
            int bw = Ui.pillW(f, labels[i]);
            boolean sel = (i == 1) == armor;
            Ui.rrect(g, bx, y + 22, bw, 18, sel ? Ui.GOLD_L : 0xCC000000);
            if (!sel) Ui.border(g, bx, y + 22, bw, 18, 0xFF5A5A66);
            Ui.textC(g, f, labels[i], bx + bw / 2, y + 27, sel ? Ui.BLACK : Ui.WHITE);
            bx += bw + 6;
        }

        // Farb-Kacheln
        int t = tile();
        for (int i = 0; i < 12; i++) {
            int tx = x + (i % 6) * (t + 10), ty = gridY() + (i / 6) * (t + 10);
            boolean sel = Settings.hitIndex == i;
            boolean hov = Ui.in(mx, my, tx, ty, t, t);
            Ui.rrect(g, tx, ty, t, t, hov ? Ui.TILE_HOVER : Ui.TILE);
            Ui.border(g, tx, ty, t, t, sel ? Ui.WHITE : (hov ? 0xFF8A6A20 : 0xFF2A2A32));
            int inner = t - 20;
            if (i == 11) {
                for (int cy = 0; cy < inner; cy += 4) {
                    for (int cx2 = 0; cx2 < inner; cx2 += 4) {
                        boolean dark = ((cx2 + cy) / 4 & 1) == 0;
                        Ui.rect(g, tx + 10 + cx2, ty + 10 + cy, Math.min(4, inner - cx2), Math.min(4, inner - cy), dark ? 0xFF202024 : 0xFF3A3A40);
                    }
                }
                Ui.rect(g, tx + 10, ty + 10 + inner / 2, inner, 1, 0xFFFF4040);
                if (Settings.hitIndex == 11) Ui.rect(g, tx + 10, ty + 10, inner, inner, (Settings.hitColor & 0xFFFFFF) | 0xDD000000);
            } else {
                Ui.rrect(g, tx + 10, ty + 10, inner, inner, COLORS[i]);
                Ui.rect(g, tx + 11, ty + 11, inner - 2, 2, 0x55FFFFFF);
            }
            if (sel) Ui.text(g, f, "✓", tx + t - 11, ty + 3, Ui.GOLD_L);
        }

        // Staerke
        int sy = sliderY();
        Ui.text(g, f, "Stärke", x, sy + 3, Ui.GRAY);
        int sx = x + 50, sw = Math.min(200, leftW() - 120);
        float st = (Settings.hitStrength - 10) / 90f;
        Ui.rect(g, sx, sy + 6, sw, 3, 0xFF3A3A44);
        Ui.rect(g, sx, sy + 6, Math.round(sw * st), 3, Ui.GOLD);
        Ui.rect(g, sx + Math.round(sw * st) - 2, sy + 2, 5, 11, Ui.GOLD_L);
        Ui.text(g, f, Settings.hitStrength + " %", sx + sw + 8, sy + 3, Ui.GRAY);
        String reset = "Vanilla";
        int rw = Ui.pillW(f, reset);
        Ui.button(g, f, reset, x + leftW() - rw, sy - 3, rw, 18, mx, my, false);
        Ui.text(g, f, Ui.fit(f, HitColor.status(), leftW() - 4), x, sy + 18, Ui.DIM);

        if (Settings.hitIndex == 11 && pickerY() + 100 < y + h) picker.draw(g, f, x, pickerY(), Math.min(leftW(), 330), 80);
        if (rightW() > 0) preview(g, f);
    }

    private void preview(GuiGraphicsExtractor g, Font f) {
        int px = x + w - rightW(), py = y, pw = rightW(), ph = h;
        Ui.rrect(g, px, py, pw, ph, 0x66000000);
        Ui.border(g, px, py, pw, ph, 0xFF3A3A44);
        Ui.rect(g, px + 10, py + 11, 3, 3, Ui.GOLD);
        Ui.text(g, f, "VORSCHAU", px + 17, py + 8, Ui.WHITE);
        int boxY = py + 24, boxH = ph - 24 - 70;
        Ui.rect(g, px + 8, boxY, pw - 16, boxH, 0xCC0A1020);
        int s = Math.max(2, Math.min((pw - 24) / 16, boxH / 34));
        int fx = px + pw / 2 - 8 * s, fy = boxY + (boxH - 32 * s) / 2;
        int tint = currentColor();
        Figure.draw(g, fx, fy, s, armor, tint, Settings.hitStrength);
        int ny = py + ph - 62;
        int col = currentColor();
        Ui.rect(g, px + 10, ny + 1, 7, 7, col);
        Ui.text(g, f, NAMES[Settings.hitIndex], px + 22, ny, Ui.WHITE);
        Ui.text(g, f, "Treffer-Farbe · sofort aktiv", px + 10, ny + 14, Ui.GRAY);
        Ui.text(g, f, "Wird sofort übernommen", px + 10, ny + 30, Ui.DIM);
    }

    private int currentColor() {
        return Settings.hitIndex == 11 ? Settings.hitColor : COLORS[Settings.hitIndex];
    }

    @Override
    public boolean click(double mx, double my, int btn, boolean dbl) {
        Font f = net.minecraft.client.Minecraft.getInstance().font;
        // Vorschau-Umschalter
        int bx = x + f.width("Vorschau") + 10;
        String[] labels = {"Ohne Rüstung", "Mit Rüstung"};
        for (int i = 0; i < 2; i++) {
            int bw = Ui.pillW(f, labels[i]);
            if (Ui.in(mx, my, bx, y + 22, bw, 18)) {
                armor = i == 1;
                return true;
            }
            bx += bw + 6;
        }
        int t = tile();
        for (int i = 0; i < 12; i++) {
            int tx = x + (i % 6) * (t + 10), ty = gridY() + (i / 6) * (t + 10);
            if (Ui.in(mx, my, tx, ty, t, t)) {
                pick(i);
                return true;
            }
        }
        int sy = sliderY();
        int sx = x + 50, sw = Math.min(200, leftW() - 120);
        if (Ui.in(mx, my, sx - 4, sy - 2, sw + 8, 16)) {
            strengthDrag = true;
            drag(mx, my);
            return true;
        }
        String reset = "Vanilla";
        int rw = Ui.pillW(f, reset);
        if (Ui.in(mx, my, x + leftW() - rw, sy - 3, rw, 18)) {
            Settings.resetVisuals();
            Settings.save();
            HitColor.apply();
            return true;
        }
        if (Settings.hitIndex == 11 && pickerY() + 100 < y + h && picker.click(mx, my)) return true;
        return false;
    }

    private void pick(int i) {
        Settings.hitIndex = i;
        Settings.hitCustom = true;
        if (i == 11) {
            if ((Settings.hitColor & 0xFFFFFF) == 0xFF2020 || Settings.hitColor == 0) picker.set(0xFFFF2020);
            else picker.set(Settings.hitColor);
            Settings.hitColor = picker.rgb();
        } else {
            Settings.hitColor = COLORS[i];
        }
        Settings.save();
        HitColor.apply();
    }

    @Override
    public void drag(double mx, double my) {
        if (strengthDrag) {
            int sx = x + 50, sw = Math.min(200, leftW() - 120);
            float t = (float) Math.max(0, Math.min(1, (mx - sx) / sw));
            Settings.hitStrength = 10 + Math.round(t * 90);
            Settings.hitCustom = true;
            HitColor.apply();
        } else if (picker.dragging()) {
            picker.drag(mx, my);
            Settings.hitColor = picker.rgb();
            Settings.hitIndex = 11;
            Settings.hitCustom = true;
            HitColor.apply();
        }
    }

    @Override
    public void release() {
        if (strengthDrag || picker.dragging()) Settings.save();
        strengthDrag = false;
        picker.release();
    }

    /** Einfache Pixel-Spielerfigur (Vorschau ohne/mit Ruestung), getoent mit der Hit-Farbe. */
    static final class Figure {
        // x, y, w, h (in Pixeln der 16x32-Figur), Farbe, Ruestungs-Flag
        private static final int[][] BODY = {
                {4, 0, 8, 8, 0xFFC69C6D, 0}, {5, 3, 2, 1, 0xFF3A2A1A, 0}, {9, 3, 2, 1, 0xFF3A2A1A, 0}, {6, 6, 4, 1, 0xFF8A5A3A, 0},
                {4, 8, 8, 12, 0xFF0AA8A8, 0}, {0, 8, 4, 12, 0xFFC69C6D, 0}, {12, 8, 4, 12, 0xFFC69C6D, 0},
                {4, 20, 4, 12, 0xFF3C3C9C, 0}, {8, 20, 4, 12, 0xFF3C3C9C, 0}};
        private static final int[][] ARMOR = {
                {3, 0, 10, 4, 0xFFD9D9D9, 1}, {3, 4, 2, 4, 0xFFD9D9D9, 1}, {11, 4, 2, 4, 0xFFD9D9D9, 1}, {4, 0, 8, 1, 0xFFFFFFFF, 1},
                {4, 8, 8, 12, 0xFFC8C8C8, 1}, {0, 8, 4, 5, 0xFFD9D9D9, 1}, {12, 8, 4, 5, 0xFFD9D9D9, 1}, {5, 14, 6, 2, 0xFFA8A8A8, 1},
                {4, 20, 8, 7, 0xFFB8B8B8, 1}, {4, 28, 4, 4, 0xFFD0D0D0, 1}, {8, 28, 4, 4, 0xFFD0D0D0, 1}};

        static void draw(GuiGraphicsExtractor g, int x, int y, int s, boolean armor, int tint, int strength) {
            for (int[] r : BODY) Ui.rect(g, x + r[0] * s, y + r[1] * s, r[2] * s, r[3] * s, r[4]);
            if (armor) for (int[] r : ARMOR) Ui.rect(g, x + r[0] * s, y + r[1] * s, r[2] * s, r[3] * s, r[4]);
            int a = Math.max(0, Math.min(255, strength * 255 / 100));
            int c = (a << 24) | (tint & 0xFFFFFF);
            for (int[] r : BODY) Ui.rect(g, x + r[0] * s, y + r[1] * s, r[2] * s, r[3] * s, c);
            if (armor) for (int[] r : ARMOR) Ui.rect(g, x + r[0] * s, y + r[1] * s, r[2] * s, r[3] * s, c);
        }
    }
}
