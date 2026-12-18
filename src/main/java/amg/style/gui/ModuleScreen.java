package amg.style.gui;

import amg.style.gui.Registry.Group;
import amg.style.gui.Registry.PageDef;
import amg.style.gui.page.Page;
import amg.style.render.Anim;
import amg.style.render.Icons;
import amg.style.render.Ui;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;

import java.nio.file.Path;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Ein Modul (z. B. Cosmetics): Kategorien links, Inhalt rechts. */
public final class ModuleScreen extends AmgScreen {
    private static final int ROW = 24;

    private final Group group;
    private int tab = 0;
    private int sel = 0;
    private List<PageDef> defs;
    private Page page;
    private final Map<String, Page> cache = new HashMap<>();
    private float listScroll = 0f;
    private int listScrollT = 0;

    public ModuleScreen(Group group, String pageId, Screen parent) {
        super("AMG Style - " + group.label, parent);
        this.group = group;
        defs = Registry.pages(group, 0);
        if (pageId != null) {
            PageDef d = Registry.find(pageId);
            if (d != null && d.group() == group) {
                tab = d.tab();
                defs = Registry.pages(group, tab);
                sel = Math.max(0, defs.indexOf(d));
            }
        }
        show(sel);
    }

    @Override
    protected String chipLabel() {
        return group.label.charAt(0) + group.label.substring(1).toLowerCase();
    }

    @Override
    protected boolean isHub() {
        return false;
    }

    private void show(int idx) {
        if (defs.isEmpty()) return;
        sel = Math.max(0, Math.min(defs.size() - 1, idx));
        PageDef d = defs.get(sel);
        page = cache.computeIfAbsent(d.id(), k -> d.make().get());
        page.attach(this);
        page.filter(search.text);
        page.onShow();
        ensureVisible();
    }

    private int lw() {
        return pw < 720 ? 150 : 190;
    }

    private int lx() {
        return px + 14;
    }

    private int ly() {
        return py + 58 + (group.tabs().length > 1 ? 28 : 0);
    }

    private int lh() {
        return py + ph - 12 - ly();
    }

    private void ensureVisible() {
        int top = sel * ROW, h = Math.max(ROW, lh());
        if (top < listScrollT) listScrollT = top;
        if (top + ROW > listScrollT + h) listScrollT = top + ROW - h;
        listScrollT = Math.max(0, Math.min(Math.max(0, defs.size() * ROW - h), listScrollT));
    }

    @Override
    protected void body(GuiGraphicsExtractor g, int mx, int my) {
        int lx = lx(), lw = lw();
        // Tabs
        String[] tabs = group.tabs();
        if (tabs.length > 1) {
            int tw = lw / tabs.length;
            for (int t = 0; t < tabs.length; t++) {
                boolean act = t == tab;
                int x = lx + t * tw;
                Ui.rect(g, x, py + 58, tw, 22, act ? Ui.GOLD : 0xCC000000);
                Ui.border(g, x, py + 58, tw, 22, Ui.GOLD);
                Ui.textC(g, font, tabs[t], x + tw / 2, py + 65, act ? Ui.BLACK : Ui.GOLD);
            }
        }
        // Kategorie-Liste
        int ly = ly(), lh = lh();
        listScroll = Anim.approach(listScroll, listScrollT, 16f);
        Ui.rect(g, lx, ly, lw, lh, 0x33000000);
        g.enableScissor(lx, ly, lx + lw, ly + lh);
        int off = Math.round(listScroll);
        boolean overList = Ui.in(mx, my, lx, ly, lw, lh);
        for (int i = 0; i < defs.size(); i++) {
            int y = ly + i * ROW - off;
            if (y + ROW < ly || y > ly + lh) continue;
            PageDef d = defs.get(i);
            boolean s = i == sel;
            boolean hov = overList && Ui.in(mx, my, lx, y, lw, ROW);
            if (s) {
                Ui.rect(g, lx, y, lw, ROW, 0x55FFB800);
                Ui.rect(g, lx, y, 2, ROW, Ui.GOLD);
            } else if (hov) {
                Ui.rect(g, lx, y, lw, ROW, 0x22FFFFFF);
            }
            Icons.draw(g, d.icon(), d.pal(), lx + 8, y + 4, 2);
            Ui.text(g, font, Ui.fit(font, d.title(), lw - 62), lx + 30, y + 8, s ? Ui.WHITE : Ui.GRAY);
            boolean on = d.active() != null && d.active().getAsBoolean();
            if (on) Ui.rect(g, lx + lw - 12, y + 10, 4, 4, Ui.GOLD);
            if (d.catId() != null) {
                int n = amg.style.pack.PackManager.count(d.catId());
                if (n > 0) Ui.textR(g, font, String.valueOf(n), lx + lw - 18, y + 8, Ui.DIM);
            }
        }
        g.disableScissor();
        if (defs.size() * ROW > lh) {
            int th = Math.max(16, lh * lh / (defs.size() * ROW));
            int ty = ly + (lh - th) * off / Math.max(1, defs.size() * ROW - lh);
            Ui.rect(g, lx + lw - 3, ty, 2, th, 0x88FFB800);
        }
        Ui.rect(g, lx + lw + 5, ly - (tabs.length > 1 ? 28 : 0), 1, lh + (tabs.length > 1 ? 28 : 0), 0x44FFFFFF);
        // Inhalt
        if (page != null) {
            int bx = lx + lw + 14, by = py + 58;
            page.bounds(bx, by, px + pw - 14 - bx, py + ph - 12 - by);
            page.render(g, font, mx, my);
        }
    }

    @Override
    protected boolean bodyClick(double mx, double my, int btn, boolean dbl) {
        int lx = lx(), lw = lw();
        String[] tabs = group.tabs();
        if (tabs.length > 1) {
            int tw = lw / tabs.length;
            for (int t = 0; t < tabs.length; t++) {
                if (Ui.in(mx, my, lx + t * tw, py + 58, tw, 22)) {
                    switchTab(t);
                    return true;
                }
            }
        }
        if (Ui.in(mx, my, lx, ly(), lw, lh())) {
            int i = (int) ((my - ly() + Math.round(listScroll)) / ROW);
            if (i >= 0 && i < defs.size() && i != sel) show(i);
            return true;
        }
        return page != null && page.click(mx, my, btn, dbl);
    }

    private void switchTab(int t) {
        if (t == tab) return;
        tab = t;
        defs = Registry.pages(group, tab);
        listScroll = 0;
        listScrollT = 0;
        show(0);
    }

    @Override
    protected boolean bodyScroll(double mx, double my, double dy) {
        if (Ui.in(mx, my, lx(), ly(), lw(), lh())) {
            int h = lh();
            listScrollT = (int) Math.max(0, Math.min(Math.max(0, defs.size() * ROW - h), listScrollT - dy * ROW * 2));
            return true;
        }
        return page != null && page.scroll(mx, my, dy);
    }

    @Override
    protected boolean bodyKey(int key) {
        if (page != null && page.key(key)) return true;
        if (page != null && page.capturesInput()) return true;
        if (key == 265) { // hoch
            show(sel - 1);
            return true;
        }
        if (key == 264) { // runter
            show(sel + 1);
            return true;
        }
        if (key == 258 && group.tabs().length > 1) { // Tab
            switchTab((tab + 1) % group.tabs().length);
            return true;
        }
        return false;
    }

    @Override
    protected boolean bodyCapturing() {
        return page != null && page.capturesInput();
    }

    @Override
    protected boolean bodyTyped(int cp) {
        return page != null && page.typed(cp);
    }

    @Override
    protected void bodyDrag(double mx, double my) {
        if (page != null) page.drag(mx, my);
    }

    @Override
    protected void bodyRelease() {
        if (page != null) page.release();
    }

    @Override
    protected void bodyDrop(List<Path> files) {
        if (page != null) page.drop(files);
    }

    @Override
    protected void onSearchChanged() {
        if (page != null) page.filter(search.text);
    }

    public void openPage(String pageId) {
        PageDef d = Registry.find(pageId);
        if (d == null) return;
        Minecraft.getInstance().gui.setScreen(new ModuleScreen(d.group(), pageId, parent));
    }
}
