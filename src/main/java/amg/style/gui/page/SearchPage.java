package amg.style.gui.page;

import amg.style.gui.AmgScreen;
import amg.style.gui.ModuleScreen;
import amg.style.gui.Search;
import amg.style.render.Anim;
import amg.style.render.Icons;
import amg.style.render.Ui;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;

import java.util.ArrayList;
import java.util.List;

/** Suchfunktion: nutzt das Suchfeld oben rechts und durchsucht alle Seiten und importierten Packs. */
public final class SearchPage implements Page {
    private int x, y, w, h;
    private List<Search.Hit> hits = new ArrayList<>();
    private String query = "";
    private float scroll, scrollT;
    private AmgScreen screen;

    @Override
    public void attach(AmgScreen screen) {
        this.screen = screen;
    }

    @Override
    public void filter(String q) {
        query = q == null ? "" : q;
        hits = Search.run(query);
        scrollT = 0;
    }

    @Override
    public void bounds(int x, int y, int w, int h) {
        this.x = x;
        this.y = y;
        this.w = w;
        this.h = h;
    }

    @Override
    public void render(GuiGraphicsExtractor g, Font f, int mx, int my) {
        Ui.text(g, f, "Suchfunktion", x, y + 2, Ui.WHITE);
        String sub = query.isEmpty() ? "Tippe oben rechts in das Suchfeld" : hits.size() + " Treffer für \"" + query + "\"";
        Ui.text(g, f, sub, x + f.width("Suchfunktion") + 12, y + 2, Ui.DIM);
        int top = y + 24, vh = h - 24;
        int max = Math.max(0, hits.size() * 26 - vh);
        scrollT = Math.max(0, Math.min(max, scrollT));
        scroll = Anim.approach(scroll, scrollT, 16f);
        int off = Math.round(scroll);
        g.enableScissor(x, top, x + w, top + vh);
        for (int i = 0; i < hits.size(); i++) {
            int ry = top + i * 26 - off;
            if (ry + 24 < top || ry > top + vh) continue;
            Search.Hit hit = hits.get(i);
            boolean hov = Ui.in(mx, my, x, ry, w, 24) && Ui.in(mx, my, x, top, w, vh);
            Ui.rrect(g, x, ry, w, 24, hov ? Ui.TILE_HOVER : Ui.TILE);
            Icons.draw(g, hit.icon(), hit.pal(), x + 6, ry + 4, 2);
            Ui.text(g, f, Ui.fit(f, hit.label(), w - 160), x + 30, ry + 8, Ui.WHITE);
            Ui.textR(g, f, hit.sub(), x + w - 10, ry + 8, Ui.GRAY);
        }
        g.disableScissor();
    }

    @Override
    public boolean click(double mx, double my, int btn, boolean dbl) {
        int top = y + 24;
        if (!Ui.in(mx, my, x, top, w, h - 24)) return false;
        int i = (int) ((my - top + Math.round(scroll)) / 26);
        if (i >= 0 && i < hits.size() && screen != null) {
            Search.Hit hit = hits.get(i);
            Minecraft.getInstance().gui.setScreen(new ModuleScreen(hit.group(), hit.pageId(), screen.parentScreen()));
            return true;
        }
        return false;
    }

    @Override
    public boolean scroll(double mx, double my, double dy) {
        if (!Ui.in(mx, my, x, y, w, h)) return false;
        scrollT -= dy * 26;
        return true;
    }
}
