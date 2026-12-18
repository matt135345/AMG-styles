package amg.style.gui.page;

import amg.style.gui.AmgScreen;
import amg.style.gui.Cat;
import amg.style.gui.FileDialog;
import amg.style.pack.PackInfo;
import amg.style.pack.PackManager;
import amg.style.render.Anim;
import amg.style.render.Icons;
import amg.style.render.TextInput;
import amg.style.render.Ui;
import amg.style.texture.PackApplier;
import amg.style.texture.PreviewCache;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Style-Raster einer Kategorie (Screenshot 1): Vorschau-Kacheln, Import, Favoriten, Umbenennen,
 * Aktivieren/Deaktivieren, Loeschen. Einfachklick waehlt, Doppelklick wendet an.
 */
public final class StylesPage implements Page {
    private static final int T = 88, GAP = 10;

    private final Cat cat;
    private final String title;
    private int x, y, w, h;
    private List<PackInfo> all = new ArrayList<>();
    private final List<PackInfo> shown = new ArrayList<>();
    private String focus;       // Datei im Detailbereich (null = Standard)
    private String pending;     // ausgewaehlter Style (null = Standard)
    private int mode = 0;       // 0 alle, 1 favoriten, 2 aktiviert
    private String query = "";
    private float scroll, scrollT;
    private String status = "";
    private long statusUntil;
    private final TextInput rename = new TextInput();
    private boolean confirmDelete;
    private long confirmAt;

    public StylesPage(Cat cat, String title) {
        this.cat = cat;
        this.title = title;
        rename.max = 40;
    }

    @Override
    public void onShow() {
        refresh();
        pending = PackManager.selected(cat.id());
        focus = pending;
    }

    private void refresh() {
        all = PackManager.list(cat.id());
        shown.clear();
        for (PackInfo p : all) {
            if (!query.isEmpty() && !p.name().toLowerCase().contains(query)) continue;
            if (mode == 1 && !p.favorite()) continue;
            if (mode == 2 && !p.enabled()) continue;
            shown.add(p);
        }
        if (focus != null && PackManager.find(cat.id(), focus) == null) focus = null;
        if (pending != null && PackManager.find(cat.id(), pending) == null) pending = null;
    }

    @Override
    public void filter(String q) {
        query = q == null ? "" : q.trim().toLowerCase();
        refresh();
        scrollT = 0;
    }

    @Override
    public void bounds(int x, int y, int w, int h) {
        this.x = x;
        this.y = y;
        this.w = w;
        this.h = h;
    }

    // ---------- Layout ----------

    private int dw() {
        return w >= 560 ? 196 : 0;
    }

    private int gridX() {
        return x;
    }

    private int gridY() {
        return y + 48 + (dw() == 0 ? 22 : 0);
    }

    private int gridW() {
        return w - (dw() > 0 ? dw() + 12 : 0);
    }

    private int gridH() {
        return y + h - 32 - gridY();
    }

    private int cols() {
        return Math.max(1, (gridW() + GAP) / (T + GAP));
    }

    private int entries() {
        return shown.size() + 1;
    }

    private int rows() {
        return (entries() + cols() - 1) / cols();
    }

    private int contentH() {
        return rows() * (T + GAP);
    }

    private void msg(String s) {
        status = s;
        statusUntil = System.currentTimeMillis() + 5000;
    }

    private PackInfo focusInfo() {
        return focus == null ? null : PackManager.find(cat.id(), focus);
    }

    // ---------- Rendering ----------

    @Override
    public void render(GuiGraphicsExtractor g, Font f, int mx, int my) {
        // Titel + Zaehler
        Ui.text(g, f, title, x, y + 2, Ui.WHITE);
        String count = all.size() + " Styles";
        int tx = x + f.width(title) + 12;
        Ui.rrect(g, tx, y, f.width(count) + 12, 14, 0x66000000);
        Ui.border(g, tx, y, f.width(count) + 12, 14, 0xFF6A6A76);
        Ui.text(g, f, count, tx + 6, y + 3, Ui.GRAY);
        String hint = "Klick = auswählen  ·  Doppelklick = anwenden";
        if (tx + f.width(count) + 30 + f.width(hint) < x + w) Ui.textR(g, f, hint, x + w, y + 3, Ui.DIM);

        // Werkzeugleiste
        int ty = y + 20;
        int bw = Ui.pillW(f, "+ Import");
        Ui.button(g, f, "+ Import", x, ty, bw, 18, mx, my, true);
        int fx = x + bw + 10;
        String[] modes = {"Alle", "★ Favoriten", "Aktiviert"};
        for (int i = 0; i < 3; i++) {
            int pw = Ui.pillW(f, modes[i]);
            boolean sel = mode == i;
            Ui.rrect(g, fx, ty, pw, 18, sel ? 0xCC3A2A08 : 0x66000000);
            if (sel) Ui.border(g, fx, ty, pw, 18, Ui.GOLD);
            Ui.textC(g, f, modes[i], fx + pw / 2, ty + 5, sel ? Ui.GOLD_L : Ui.GRAY);
            fx += pw + 4;
        }
        String drop = "ZIP ins Fenster ziehen";
        if (fx + f.width(drop) + 20 < x + w - (dw() > 0 ? dw() + 12 : 0)) Ui.textR(g, f, drop, x + w - (dw() > 0 ? dw() + 12 : 0), ty + 5, Ui.DIM);

        if (dw() == 0) actions(g, f, x, y + 42, w, mx, my, true);

        grid(g, f, mx, my);
        if (dw() > 0) detail(g, f, mx, my);
        footer(g, f, mx, my);
    }

    private void grid(GuiGraphicsExtractor g, Font f, int mx, int my) {
        int gx = gridX(), gy = gridY(), gw = gridW(), gh = gridH();
        int max = Math.max(0, contentH() - gh);
        scrollT = Math.max(0, Math.min(max, scrollT));
        scroll = Anim.approach(scroll, scrollT, 16f);
        int off = Math.round(scroll);
        int cols = cols();
        g.enableScissor(gx, gy, gx + gw, gy + gh);
        boolean inGrid = Ui.in(mx, my, gx, gy, gw, gh);
        for (int i = 0; i < entries(); i++) {
            int tx = gx + (i % cols) * (T + GAP);
            int ty = gy + (i / cols) * (T + GAP) - off;
            if (ty + T < gy || ty > gy + gh) continue;
            PackInfo p = i == 0 ? null : shown.get(i - 1);
            String file = p == null ? null : p.file();
            boolean isPending = Objects.equals(file, pending);
            boolean isFocus = Objects.equals(file, focus);
            boolean hov = inGrid && Ui.in(mx, my, tx, ty, T, T);
            Ui.rrect(g, tx, ty, T, T, hov ? Ui.TILE_HOVER : Ui.TILE);
            Ui.border(g, tx, ty, T, T, isPending ? Ui.GOLD : (isFocus ? 0xFFB0B0BA : (hov ? 0xFF8A6A20 : 0xFF2A2A32)));
            if (p == null) {
                Icons.draw(g, cat.icon(), cat.pal(), tx + T / 2 - 16, ty + 18, 4);
                Ui.rect(g, tx + 4, ty + 4, f.width("STANDARD") + 8, 12, 0xCC000000);
                Ui.text(g, f, "STANDARD", tx + 8, ty + 6, Ui.WHITE);
            } else {
                PreviewCache.Preview pv = PreviewCache.get(cat.id(), p.file(), cat.previews());
                if (pv == null) {
                    Ui.textC(g, f, "...", tx + T / 2, ty + 32, Ui.DIM);
                } else if (pv.empty()) {
                    Icons.draw(g, cat.icon(), cat.pal(), tx + T / 2 - 16, ty + 18, 4);
                } else {
                    PreviewCache.draw(g, pv, tx + 8, ty + 6, T - 16);
                }
                Ui.textC(g, f, Ui.fit(f, p.name(), T - 8), tx + T / 2, ty + T - 14, Ui.WHITE);
                Ui.text(g, f, p.favorite() ? "★" : "☆", tx + 5, ty + 4, p.favorite() ? Ui.GOLD_L : Ui.DIM);
                if (!p.enabled()) {
                    Ui.rect(g, tx + 1, ty + 1, T - 2, T - 2, 0xAA000000);
                    Ui.textC(g, f, "AUS", tx + T / 2, ty + T / 2 - 4, Ui.RED);
                }
            }
            if (isPending && (p == null || p.enabled())) Ui.text(g, f, "✓", tx + T - 12, ty + 4, Ui.GOLD_L);
        }
        if (entries() == 1) {
            String m = all.isEmpty() ? "Noch keine Packs. Mit \"+ Import\" oder per Drag & Drop hinzufügen."
                    : "Keine Treffer.";
            Ui.text(g, f, Ui.fit(f, m, gw - (T + GAP) - 8), gx + T + GAP + 8, gy + T / 2 - 4, Ui.DIM);
        }
        g.disableScissor();
        if (max > 0) {
            int th = Math.max(16, gh * gh / contentH());
            Ui.rect(g, gx + gw + 2, gy + (gh - th) * off / Math.max(1, max), 2, th, 0x88FFB800);
        }
    }

    private void detail(GuiGraphicsExtractor g, Font f, int mx, int my) {
        int dx = x + w - dw(), dy = gridY(), dwid = dw(), dh = gridH();
        Ui.rrect(g, dx, dy, dwid, dh, 0x66000000);
        Ui.border(g, dx, dy, dwid, dh, 0xFF3A3A44);
        PackInfo p = focusInfo();
        Ui.text(g, f, "VORSCHAU", dx + 10, dy + 8, Ui.GOLD);
        int box = Math.min(dwid - 24, 120);
        int bx = dx + dwid / 2 - box / 2, by = dy + 22;
        Ui.rect(g, bx, by, box, box, 0xAA101018);
        if (p == null) {
            Icons.draw(g, cat.icon(), cat.pal(), bx + box / 2 - 24, by + box / 2 - 24, 6);
        } else {
            PreviewCache.Preview pv = PreviewCache.get(cat.id(), p.file(), cat.previews());
            if (pv != null && !pv.empty()) PreviewCache.draw(g, pv, bx, by, box);
            else Icons.draw(g, cat.icon(), cat.pal(), bx + box / 2 - 24, by + box / 2 - 24, 6);
        }
        int ty = by + box + 8;
        if (rename.active) {
            rename.draw(g, f, dx + 10, ty - 2, dwid - 20, 16, "Name");
        } else {
            Ui.text(g, f, Ui.fit(f, p == null ? "Standard" : p.name(), dwid - 20), dx + 10, ty, Ui.WHITE);
        }
        String sub = p == null ? "Vanilla-Texturen" : sizeText(p.size()) + " · " + (p.enabled() ? "aktiviert" : "deaktiviert");
        Ui.text(g, f, Ui.fit(f, sub, dwid - 20), dx + 10, ty + 12, Ui.GRAY);
        actions(g, f, dx + 10, ty + 28, dwid - 20, mx, my, false);
    }

    private static String sizeText(long b) {
        if (b < 1024) return b + " B";
        if (b < 1024 * 1024) return (b / 1024) + " KB";
        return String.format("%.1f MB", b / 1048576.0);
    }

    /** Aktionsknoepfe fuer das fokussierte Pack (senkrecht im Detailbereich oder waagerecht bei schmalem Fenster). */
    private void actions(GuiGraphicsExtractor g, Font f, int ax, int ay, int aw, int mx, int my, boolean horizontal) {
        PackInfo p = focusInfo();
        if (confirmDelete && System.currentTimeMillis() - confirmAt > 4000) confirmDelete = false;
        String[] labels = {
                "Anwenden",
                p != null && p.favorite() ? "★ Favorit" : "☆ Favorit",
                "Umbenennen",
                p != null && !p.enabled() ? "Aktivieren" : "Deaktivieren",
                confirmDelete ? "Sicher? Löschen" : "Löschen"
        };
        int n = p == null ? 1 : labels.length;
        int cx = ax;
        for (int i = 0; i < n; i++) {
            if (horizontal) {
                int bw = Ui.pillW(f, labels[i]);
                Ui.button(g, f, labels[i], cx, ay, bw, 16, mx, my, i == 0);
                cx += bw + 4;
            } else {
                Ui.button(g, f, labels[i], ax, ay + i * 22, aw, 18, mx, my, i == 0);
            }
        }
    }

    private int actionAt(Font f, double mx, double my, int ax, int ay, int aw, boolean horizontal) {
        PackInfo p = focusInfo();
        String[] labels = {"Anwenden", "★ Favorit", "Umbenennen", "Deaktivieren", "Sicher? Löschen"};
        int n = p == null ? 1 : labels.length;
        int cx = ax;
        for (int i = 0; i < n; i++) {
            if (horizontal) {
                int bw = Ui.pillW(f, labels[i]);
                if (Ui.in(mx, my, cx, ay, bw, 16)) return i;
                cx += bw + 4;
            } else if (Ui.in(mx, my, ax, ay + i * 22, aw, 18)) {
                return i;
            }
        }
        return -1;
    }

    private void footer(GuiGraphicsExtractor g, Font f, int mx, int my) {
        int fy = y + h - 24;
        Ui.rect(g, x, fy - 6, w, 1, 0x33FFFFFF);
        boolean show = System.currentTimeMillis() < statusUntil;
        String left = show ? status : (PackManager.selected(cat.id()) != null ? "1 aktiv" : "Standard aktiv");
        Ui.text(g, f, Ui.fit(f, left, w - 300), x, fy + 5, show ? Ui.GOLD_L : Ui.GRAY);
        boolean dirty = !Objects.equals(pending, PackManager.selected(cat.id()));
        String ab = dirty ? "Anwenden" : "Angewendet ✓";
        int bw = Math.max(110, Ui.pillW(f, ab));
        int bx = x + w - bw;
        Ui.rrect(g, bx, fy, bw, 20, dirty ? Ui.GOLD : 0x4400C080);
        Ui.border(g, bx, fy, bw, 20, dirty ? Ui.GOLD_L : 0xFF00C080);
        Ui.textC(g, f, ab, bx + bw / 2, fy + 6, dirty ? Ui.BLACK : 0xFF00E0A0);
        String rs = "Zurücksetzen";
        int rw = Ui.pillW(f, rs) + 10;
        Ui.button(g, f, rs, bx - 10 - rw, fy, rw, 20, mx, my, false);
    }

    // ---------- Eingaben ----------

    @Override
    public boolean click(double mx, double my, int btn, boolean dbl) {
        Font f = net.minecraft.client.Minecraft.getInstance().font;
        if (rename.active && !Ui.in(mx, my, rename.x, rename.y, rename.w, rename.h)) commitRename();
        else if (rename.active) {
            return true;
        }
        int ty = y + 20;
        // Import
        int bw = Ui.pillW(f, "+ Import");
        if (Ui.in(mx, my, x, ty, bw, 18)) {
            importDialog();
            return true;
        }
        int fx = x + bw + 10;
        String[] modes = {"Alle", "★ Favoriten", "Aktiviert"};
        for (int i = 0; i < 3; i++) {
            int pw = Ui.pillW(f, modes[i]);
            if (Ui.in(mx, my, fx, ty, pw, 18)) {
                mode = i;
                refresh();
                scrollT = 0;
                return true;
            }
            fx += pw + 4;
        }
        // Fusszeile
        int fy = y + h - 24;
        String ab = !Objects.equals(pending, PackManager.selected(cat.id())) ? "Anwenden" : "Angewendet ✓";
        int abw = Math.max(110, Ui.pillW(f, ab));
        int bx = x + w - abw;
        if (Ui.in(mx, my, bx, fy, abw, 20)) {
            applyPending();
            return true;
        }
        int rw = Ui.pillW(f, "Zurücksetzen") + 10;
        if (Ui.in(mx, my, bx - 10 - rw, fy, rw, 20)) {
            pending = null;
            focus = null;
            applyPending();
            return true;
        }
        // Aktionen
        int a;
        if (dw() > 0) {
            int dx = x + w - dw(), dy = gridY();
            int box = Math.min(dw() - 24, 120);
            a = actionAt(f, mx, my, dx + 10, dy + 22 + box + 8 + 28, dw() - 20, false);
        } else {
            a = actionAt(f, mx, my, x, y + 42, w, true);
        }
        if (a >= 0) {
            action(a);
            return true;
        }
        // Raster
        int gx = gridX(), gy = gridY(), gw = gridW(), gh = gridH();
        if (Ui.in(mx, my, gx, gy, gw, gh)) {
            int col = (int) ((mx - gx) / (T + GAP));
            int row = (int) ((my - gy + Math.round(scroll)) / (T + GAP));
            double inX = (mx - gx) - col * (T + GAP), inY = (my - gy + Math.round(scroll)) - row * (T + GAP);
            int i = row * cols() + col;
            if (col < cols() && i >= 0 && i < entries() && inX < T && inY < T) {
                PackInfo p = i == 0 ? null : shown.get(i - 1);
                if (p != null && inX < 18 && inY < 18) {
                    PackManager.setFavorite(cat.id(), p.file(), !p.favorite());
                    refresh();
                    return true;
                }
                focus = p == null ? null : p.file();
                confirmDelete = false;
                if (p == null || p.enabled()) pending = focus;
                else msg("Pack ist deaktiviert. Erst aktivieren.");
                if (dbl && (p == null || p.enabled())) applyPending();
                return true;
            }
        }
        return false;
    }

    private void action(int a) {
        PackInfo p = focusInfo();
        switch (a) {
            case 0 -> {
                if (p != null && !p.enabled()) msg("Pack ist deaktiviert. Erst aktivieren.");
                else {
                    pending = focus;
                    applyPending();
                }
            }
            case 1 -> {
                if (p != null) {
                    PackManager.setFavorite(cat.id(), p.file(), !p.favorite());
                    refresh();
                }
            }
            case 2 -> {
                if (p != null) {
                    rename.text = p.name();
                    rename.active = true;
                }
            }
            case 3 -> {
                if (p != null) {
                    boolean was = p.enabled();
                    PackManager.setEnabled(cat.id(), p.file(), !was);
                    if (was && Objects.equals(pending, p.file())) pending = null;
                    refresh();
                    PackApplier.apply();
                    msg(was ? "Pack deaktiviert" : "Pack aktiviert");
                }
            }
            case 4 -> {
                if (p != null) {
                    if (confirmDelete) {
                        PackManager.delete(cat.id(), p.file());
                        PreviewCache.invalidate(cat.id(), p.file());
                        confirmDelete = false;
                        focus = null;
                        refresh();
                        msg("Pack gelöscht: " + p.name());
                        PackApplier.apply();
                    } else {
                        confirmDelete = true;
                        confirmAt = System.currentTimeMillis();
                    }
                }
            }
            default -> {
            }
        }
    }

    private void commitRename() {
        PackInfo p = focusInfo();
        rename.active = false;
        if (p != null) {
            PackManager.rename(cat.id(), p.file(), rename.text);
            refresh();
            msg("Umbenannt");
        }
    }

    private void applyPending() {
        PackManager.select(cat.id(), pending);
        msg(PackApplier.apply());
    }

    private void importDialog() {
        List<Path> files = FileDialog.pickZips();
        if (files == null) {
            msg("Datei-Dialog nicht verfügbar. Bitte die ZIP ins Fenster ziehen.");
            return;
        }
        if (!files.isEmpty()) drop(files);
    }

    @Override
    public void drop(List<Path> files) {
        PackManager.ImportResult r = PackManager.importFiles(cat.id(), files);
        refresh();
        if (r.imported() > 0) {
            // Neuestes Pack im Detailbereich zeigen
            msg(r.imported() + " Pack(s) dauerhaft gespeichert");
            if (!r.messages().isEmpty() && r.imported() < files.size()) msg(r.messages().get(r.messages().size() - 1));
        } else {
            msg(r.messages().isEmpty() ? "Nichts importiert" : r.messages().get(0));
        }
    }

    @Override
    public boolean scroll(double mx, double my, double dy) {
        if (!Ui.in(mx, my, gridX(), gridY(), gridW() + 6, gridH())) return false;
        scrollT -= dy * 36;
        return true;
    }

    @Override
    public boolean capturesInput() {
        return rename.active;
    }

    @Override
    public boolean typed(int cp) {
        return rename.typed(cp);
    }

    @Override
    public boolean key(int key) {
        if (rename.active) {
            if (key == 257 || key == 335) {
                commitRename();
                return true;
            }
            rename.key(key);
            return true;
        }
        if (key == 257 || key == 335) { // Enter = anwenden
            applyPending();
            return true;
        }
        return false;
    }

    @Override
    public void attach(AmgScreen screen) {
    }
}
