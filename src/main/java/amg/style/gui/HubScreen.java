package amg.style.gui;

import amg.style.config.Settings;
import amg.style.gui.Registry.Group;
import amg.style.render.Icons;
import amg.style.render.Ui;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;

import java.util.ArrayList;
import java.util.List;

/** Hauptmenue mit den sechs Kategorie-Kacheln (Screenshot 3). */
public final class HubScreen extends AmgScreen {
    private List<Search.Hit> hits = new ArrayList<>();
    private int hitScroll;

    public HubScreen() {
        super("AMG Style", null);
    }

    @Override
    protected String chipLabel() {
        return "Cosmetics";
    }

    @Override
    protected boolean isHub() {
        return true;
    }

    private int[] tile(int i) {
        int pad = 16, top = py + 86, gap = 14;
        int w = (pw - pad * 2 - gap * 2) / 3;
        int h = (ph - 86 - pad - gap) / 2;
        return new int[]{px + pad + (i % 3) * (w + gap), top + (i / 3) * (h + gap), w, h};
    }

    @Override
    protected void body(GuiGraphicsExtractor g, int mx, int my) {
        int total = Registry.totalModules(), act = Registry.activeModules();
        Ui.rect(g, px + 14, py + 58, 2, 12, Ui.GOLD);
        Ui.text(g, font, "SETTINGS & MODULES", px + 22, py + 60, Ui.GOLD_L);
        String chip = act + " / " + total + " aktiv";
        int cx = px + 22 + font.width("SETTINGS & MODULES") + 12;
        Ui.rrect(g, cx, py + 56, font.width(chip) + 16, 18, 0x88000000);
        Ui.textC(g, font, chip, cx + (font.width(chip) + 16) / 2, py + 61, Ui.GOLD);

        // Stil-Auswahl + Alle Module
        int rx = px + pw - 14;
        String all = "Alle Module";
        int aw = font.width(all) + 20;
        Ui.button(g, font, all, rx - aw, py + 56, aw, 18, mx, my, false);
        rx -= aw + 12;
        for (int i = 2; i >= 0; i--) {
            String s = Settings.STYLE_NAMES[i];
            int w = font.width(s) + 14;
            boolean sel = Settings.guiStyle == i;
            boolean hov = Ui.in(mx, my, rx - w, py + 56, w, 18);
            Ui.rect(g, rx - w, py + 56, w, 18, sel ? 0xCC3A2A08 : (hov ? 0x33FFFFFF : 0x66000000));
            if (sel) Ui.border(g, rx - w, py + 56, w, 18, Ui.GOLD);
            Ui.textC(g, font, s, rx - w / 2, py + 61, sel ? Ui.GOLD_L : Ui.GRAY);
            rx -= w + 2;
        }
        Ui.textR(g, font, "STIL", rx - 6, py + 61, Ui.DIM);

        if (!search.text.isEmpty()) {
            drawResults(g, mx, my);
            return;
        }
        Group[] groups = Group.values();
        int scale = ph < 440 ? 3 : 5;
        for (int i = 0; i < 6; i++) {
            Group gr = groups[i];
            int[] r = tile(i);
            boolean hov = Ui.in(mx, my, r[0], r[1], r[2], r[3]);
            if (hov) Ui.rrect(g, r[0], r[1], r[2], r[3], 0x22FFFFFF);
            int ix = r[0] + r[2] / 2 - 4 * scale;
            int iy = r[1] + r[3] / 2 - 4 * scale - 22;
            Icons.draw(g, gr.icon, gr.pal, ix, iy + (hov ? -2 : 0), scale);
            Ui.textC(g, font, gr.label, r[0] + r[2] / 2, r[1] + r[3] - 46, Ui.WHITE);
            int mods = Registry.moduleCount(gr), on = Registry.activeCount(gr);
            String sub = mods + " Module" + (on > 0 ? " · " + on + " an" : "");
            Ui.textC(g, font, sub, r[0] + r[2] / 2, r[1] + r[3] - 32, Ui.GRAY);
            Ui.rect(g, r[0] + 8, r[1] + r[3] - 14, r[2] - 16, 2, 0x66808090);
            int bar = mods == 0 ? 0 : (r[2] - 16) * on / mods;
            if (on > 0) Ui.rect(g, r[0] + 8, r[1] + r[3] - 14, Math.max(8, bar), 2, Ui.GOLD);
            if (gr == Group.VISUALS) {
                int bw = font.width("NEU") + 8;
                Ui.rect(g, r[0] + r[2] / 2 + 4 * scale + 6, iy - 6, bw, 11, Ui.GOLD);
                Ui.text(g, font, "NEU", r[0] + r[2] / 2 + 4 * scale + 10, iy - 4, Ui.BLACK);
            }
        }
    }

    private void drawResults(GuiGraphicsExtractor g, int mx, int my) {
        int x = px + 16, y = py + 86, w = pw - 32, h = ph - 86 - 14;
        Ui.text(g, font, hits.size() + " Treffer für \"" + search.text + "\"", x, y - 12, Ui.GRAY);
        g.enableScissor(x, y, x + w, y + h);
        for (int i = 0; i < hits.size(); i++) {
            int ry = y + i * 26 - hitScroll;
            if (ry + 24 < y || ry > y + h) continue;
            Search.Hit hit = hits.get(i);
            boolean hov = Ui.in(mx, my, x, ry, w, 24) && Ui.in(mx, my, x, y, w, h);
            Ui.rrect(g, x, ry, w, 24, hov ? Ui.TILE_HOVER : Ui.TILE);
            Icons.draw(g, hit.icon(), hit.pal(), x + 6, ry + 4, 2);
            Ui.text(g, font, hit.label(), x + 30, ry + 8, Ui.WHITE);
            Ui.textR(g, font, hit.sub(), x + w - 10, ry + 8, Ui.GRAY);
        }
        g.disableScissor();
    }

    @Override
    protected void onSearchChanged() {
        hits = Search.run(search.text);
        hitScroll = 0;
    }

    @Override
    protected boolean bodyScroll(double mx, double my, double dy) {
        if (search.text.isEmpty()) return false;
        hitScroll = (int) Math.max(0, Math.min(Math.max(0, hits.size() * 26 - (ph - 100)), hitScroll - dy * 26));
        return true;
    }

    @Override
    protected boolean bodyClick(double mx, double my, int btn, boolean dbl) {
        Minecraft mc = Minecraft.getInstance();
        // Stil-Knoepfe / Alle Module
        int rx = px + pw - 14;
        String all = "Alle Module";
        int aw = font.width(all) + 20;
        if (Ui.in(mx, my, rx - aw, py + 56, aw, 18)) {
            mc.gui.setScreen(new ModuleScreen(Group.UTILITY, "utility:0:modules", this));
            return true;
        }
        rx -= aw + 12;
        for (int i = 2; i >= 0; i--) {
            int w = font.width(Settings.STYLE_NAMES[i]) + 14;
            if (Ui.in(mx, my, rx - w, py + 56, w, 18)) {
                Settings.guiStyle = i;
                Settings.save();
                return true;
            }
            rx -= w + 2;
        }
        if (!search.text.isEmpty()) {
            int x = px + 16, y = py + 86, w = pw - 32, h = ph - 86 - 14;
            if (Ui.in(mx, my, x, y, w, h)) {
                int i = (int) ((my - y + hitScroll) / 26);
                if (i >= 0 && i < hits.size()) {
                    Search.Hit hit = hits.get(i);
                    mc.gui.setScreen(new ModuleScreen(hit.group(), hit.pageId(), this));
                }
            }
            return true;
        }
        Group[] groups = Group.values();
        for (int i = 0; i < 6; i++) {
            int[] r = tile(i);
            if (Ui.in(mx, my, r[0], r[1], r[2], r[3])) {
                mc.gui.setScreen(new ModuleScreen(groups[i], null, this));
                return true;
            }
        }
        return false;
    }

    @Override
    protected boolean bodyKey(int key) {
        // Zahlen 1-6 oeffnen die Kategorien (Tastaturbedienung)
        if (key >= 49 && key <= 54) {
            Minecraft.getInstance().gui.setScreen(new ModuleScreen(Group.values()[key - 49], null, this));
            return true;
        }
        return false;
    }
}
