package amg.style.gui.page;

import amg.style.config.Settings;
import amg.style.render.Icons;
import amg.style.render.Icons.Bitmap;
import amg.style.render.Ui;
import amg.style.visual.Effects;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;

/** Auswahl eines Partikel-Effekts (Death Effects bzw. Treffer-Partikel) mit Test-Knopf. */
public final class EffectsPage implements Page {
    private static final int[] AMOUNTS = {5, 12, 20, 30};

    private final boolean hit;
    private int x, y, w, h;
    private long testedAt;
    private String note = "";

    public EffectsPage(boolean hit) {
        this.hit = hit;
    }

    private String current() {
        return hit ? Settings.hitParticle : Settings.deathEffect;
    }

    @Override
    public void bounds(int x, int y, int w, int h) {
        this.x = x;
        this.y = y;
        this.w = w;
        this.h = h;
    }

    private int cols() {
        return Math.max(2, Math.min(5, (w + 10) / 130));
    }

    private int tw() {
        return (w - (cols() - 1) * 10) / cols();
    }

    @Override
    public void render(GuiGraphicsExtractor g, Font f, int mx, int my) {
        String title = hit ? "Particles" : "Death Effects";
        Ui.text(g, f, title, x, y + 2, Ui.WHITE);
        String desc = hit ? "Partikel, wenn du einen Gegner triffst" : "Partikel, wenn ein Gegner stirbt";
        Ui.text(g, f, Ui.fit(f, desc, w - f.width(title) - 20), x + f.width(title) + 12, y + 2, Ui.DIM);

        String[] ids = Effects.IDS, names = Effects.NAMES;
        int tw = tw(), cols = cols();
        for (int i = 0; i < ids.length; i++) {
            int tx = x + (i % cols) * (tw + 10), ty = y + 24 + (i / cols) * 74;
            boolean sel = ids[i].equals(current());
            boolean hov = Ui.in(mx, my, tx, ty, tw, 64);
            Ui.rrect(g, tx, ty, tw, 64, hov ? Ui.TILE_HOVER : Ui.TILE);
            Ui.border(g, tx, ty, tw, 64, sel ? Ui.GOLD : (hov ? 0xFF8A6A20 : 0xFF2A2A32));
            Icons.draw(g, Effects.ICONS[i], Effects.PALS[i], tx + tw / 2 - 12, ty + 8, 3);
            Ui.textC(g, f, names[i], tx + tw / 2, ty + 44, sel ? Ui.GOLD_L : Ui.WHITE);
            if (sel) Ui.text(g, f, "✓", tx + tw - 12, ty + 4, Ui.GOLD_L);
        }
        int rows = (ids.length + cols - 1) / cols;
        int by = y + 24 + rows * 74 + 4;
        Ui.text(g, f, "Menge", x, by + 4, Ui.GRAY);
        int bx = x + 44;
        for (int a : AMOUNTS) {
            String s = String.valueOf(a);
            int bw = 30;
            boolean sel = Settings.effectAmount == a;
            Ui.rrect(g, bx, by, bw, 18, sel ? 0xCC3A2A08 : 0x66000000);
            if (sel) Ui.border(g, bx, by, bw, 18, Ui.GOLD);
            Ui.textC(g, f, s, bx + bw / 2, by + 5, sel ? Ui.GOLD_L : Ui.GRAY);
            bx += bw + 4;
        }
        String test = "Testen";
        int tbw = Ui.pillW(f, test) + 20;
        Ui.button(g, f, test, bx + 10, by, tbw, 18, mx, my, true);
        if (System.currentTimeMillis() - testedAt < 4000) Ui.text(g, f, note, bx + 20 + tbw, by + 5, Ui.GOLD_L);
        Ui.text(g, f, "Rein clientseitig und kosmetisch. Gespeichert wird sofort.", x, by + 28, Ui.DIM);
    }

    @Override
    public boolean click(double mx, double my, int btn, boolean dbl) {
        Font f = net.minecraft.client.Minecraft.getInstance().font;
        String[] ids = Effects.IDS;
        int tw = tw(), cols = cols();
        for (int i = 0; i < ids.length; i++) {
            int tx = x + (i % cols) * (tw + 10), ty = y + 24 + (i / cols) * 74;
            if (Ui.in(mx, my, tx, ty, tw, 64)) {
                if (hit) Settings.hitParticle = ids[i];
                else Settings.deathEffect = ids[i];
                Settings.save();
                return true;
            }
        }
        int rows = (ids.length + cols - 1) / cols;
        int by = y + 24 + rows * 74 + 4;
        int bx = x + 44;
        for (int a : AMOUNTS) {
            if (Ui.in(mx, my, bx, by, 30, 18)) {
                Settings.effectAmount = a;
                Settings.save();
                return true;
            }
            bx += 34;
        }
        int tbw = Ui.pillW(f, "Testen") + 20;
        if (Ui.in(mx, my, bx + 10, by, tbw, 18)) {
            testedAt = System.currentTimeMillis();
            String cur = current();
            if ("none".equals(cur)) note = "Erst einen Effekt wählen";
            else note = Effects.test(cur) ? "Effekt vor dir gestartet" : "Nur in einer Welt möglich";
            return true;
        }
        return false;
    }
}
