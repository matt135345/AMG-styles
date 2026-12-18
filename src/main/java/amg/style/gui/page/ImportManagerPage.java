package amg.style.gui.page;

import amg.style.gui.Cat;
import amg.style.gui.FileDialog;
import amg.style.gui.Registry;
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

/** Alle importierten Packs aller Kategorien: importieren, umbenennen, aktivieren/deaktivieren, loeschen. */
public final class ImportManagerPage implements Page {
    private static final int ROW = 30;

    private int x, y, w, h;
    private final List<Cat> cats = new ArrayList<>();
    private int target = 0;
    private List<PackInfo> rows = new ArrayList<>();
    private float scroll, scrollT;
    private String status = "";
    private long statusUntil;
    private String query = "";
    private PackInfo renaming;
    private final TextInput rename = new TextInput();
    private PackInfo confirm;
    private long confirmAt;

    public ImportManagerPage() {
        for (Cat c : Registry.cats()) cats.add(c);
        rename.max = 40;
    }

    @Override
    public void onShow() {
        reload();
    }

    private void reload() {
        rows = new ArrayList<>();
        for (Cat c : cats) {
            for (PackInfo p : PackManager.list(c.id())) {
                if (query.isEmpty() || p.name().toLowerCase().contains(query) || c.name().toLowerCase().contains(query)) rows.add(p);
            }
        }
    }

    @Override
    public void filter(String q) {
        query = q == null ? "" : q.trim().toLowerCase();
        reload();
        scrollT = 0;
    }

    @Override
    public void bounds(int x, int y, int w, int h) {
        this.x = x;
        this.y = y;
        this.w = w;
        this.h = h;
    }

    private void msg(String s) {
        status = s;
        statusUntil = System.currentTimeMillis() + 5000;
    }

    private Cat cat(String id) {
        return Registry.cat(id);
    }

    @Override
    public void render(GuiGraphicsExtractor g, Font f, int mx, int my) {
        Ui.text(g, f, "Import Manager", x, y + 2, Ui.WHITE);
        long total = 0;
        for (PackInfo p : rows) total += p.size();
        String info = rows.size() + " Packs · " + (total / 1024 / 1024) + " MB";
        Ui.text(g, f, info, x + f.width("Import Manager") + 12, y + 2, Ui.DIM);

        // Import in Zielkategorie
        int ty = y + 20;
        String imp = "+ Import";
        int bw = Ui.pillW(f, imp);
        Ui.button(g, f, imp, x, ty, bw, 18, mx, my, true);
        int cx = x + bw + 10;
        Ui.text(g, f, "Ziel:", cx, ty + 5, Ui.GRAY);
        cx += 32;
        Ui.button(g, f, "<", cx, ty, 18, 18, mx, my, false);
        String cn = cats.get(target).name();
        Ui.rect(g, cx + 20, ty, 110, 18, 0x88000000);
        Ui.textC(g, f, Ui.fit(f, cn, 104), cx + 75, ty + 5, Ui.GOLD_L);
        Ui.button(g, f, ">", cx + 132, ty, 18, 18, mx, my, false);
        if (System.currentTimeMillis() < statusUntil) Ui.text(g, f, Ui.fit(f, status, x + w - cx - 170), cx + 160, ty + 5, Ui.GOLD_L);
        else Ui.text(g, f, "oder ZIP ins Fenster ziehen", cx + 160, ty + 5, Ui.DIM);

        // Liste
        int top = y + 46, vh = h - 46;
        int max = Math.max(0, rows.size() * ROW - vh);
        scrollT = Math.max(0, Math.min(max, scrollT));
        scroll = Anim.approach(scroll, scrollT, 16f);
        int off = Math.round(scroll);
        if (confirm != null && System.currentTimeMillis() - confirmAt > 4000) confirm = null;
        g.enableScissor(x, top, x + w, top + vh);
        boolean inside = Ui.in(mx, my, x, top, w, vh);
        for (int i = 0; i < rows.size(); i++) {
            int ry = top + i * ROW - off;
            if (ry + ROW < top || ry > top + vh) continue;
            PackInfo p = rows.get(i);
            Cat c = cat(p.category());
            Ui.rrect(g, x, ry, w, ROW - 4, inside && Ui.in(mx, my, x, ry, w, ROW - 4) ? Ui.TILE_HOVER : Ui.TILE);
            PreviewCache.Preview pv = PreviewCache.get(p.category(), p.file(), c.previews());
            if (pv != null && !pv.empty()) PreviewCache.draw(g, pv, x + 4, ry + 1, 22);
            else Icons.draw(g, c.icon(), c.pal(), x + 7, ry + 4, 2);
            boolean editing = renaming != null && renaming.key().equals(p.key()) && rename.active;
            if (editing) rename.draw(g, f, x + 32, ry + 3, Math.max(80, w / 3), 17, "Name");
            else Ui.text(g, f, Ui.fit(f, p.name(), w / 3), x + 32, ry + 7, p.enabled() ? Ui.WHITE : Ui.DIM);
            Ui.text(g, f, c.name(), x + 32 + w / 3 + 10, ry + 7, Ui.GRAY);
            // Aktionen rechts: Aktiv | Umbenennen | Loeschen
            int ax = x + w - 8 - 76 - 90 - 70;
            Ui.button(g, f, p.enabled() ? "Aktiv" : "Aus", ax, ry + 2, 60, 18, mx, my, p.enabled());
            Ui.button(g, f, "Umbenennen", ax + 64, ry + 2, 90, 18, mx, my, false);
            boolean conf = confirm != null && confirm.key().equals(p.key());
            Ui.button(g, f, conf ? "Sicher?" : "Löschen", ax + 158, ry + 2, 70, 18, mx, my, false);
        }
        if (rows.isEmpty()) Ui.text(g, f, "Noch keine Packs importiert.", x + 4, top + 8, Ui.DIM);
        g.disableScissor();
    }

    @Override
    public boolean click(double mx, double my, int btn, boolean dbl) {
        Font f = net.minecraft.client.Minecraft.getInstance().font;
        if (rename.active) commitRename();
        int ty = y + 20;
        int bw = Ui.pillW(f, "+ Import");
        if (Ui.in(mx, my, x, ty, bw, 18)) {
            List<Path> files = FileDialog.pickZips();
            if (files == null) msg("Datei-Dialog nicht verfügbar. Bitte die ZIP ins Fenster ziehen.");
            else if (!files.isEmpty()) drop(files);
            return true;
        }
        int cx = x + bw + 10 + 32;
        if (Ui.in(mx, my, cx, ty, 18, 18)) {
            target = (target + cats.size() - 1) % cats.size();
            return true;
        }
        if (Ui.in(mx, my, cx + 132, ty, 18, 18) || Ui.in(mx, my, cx + 20, ty, 110, 18)) {
            target = (target + 1) % cats.size();
            return true;
        }
        int top = y + 46, vh = h - 46;
        if (!Ui.in(mx, my, x, top, w, vh)) return false;
        int i = (int) ((my - top + Math.round(scroll)) / ROW);
        if (i < 0 || i >= rows.size()) return false;
        PackInfo p = rows.get(i);
        int ry = top + i * ROW - Math.round(scroll);
        int ax = x + w - 8 - 76 - 90 - 70;
        if (Ui.in(mx, my, ax, ry + 2, 60, 18)) {
            PackManager.setEnabled(p.category(), p.file(), !p.enabled());
            reload();
            PackApplier.apply();
            return true;
        }
        if (Ui.in(mx, my, ax + 64, ry + 2, 90, 18)) {
            renaming = p;
            rename.text = p.name();
            rename.active = true;
            return true;
        }
        if (Ui.in(mx, my, ax + 158, ry + 2, 70, 18)) {
            if (confirm != null && confirm.key().equals(p.key())) {
                PackManager.delete(p.category(), p.file());
                PreviewCache.invalidate(p.category(), p.file());
                confirm = null;
                reload();
                PackApplier.apply();
                msg("Pack gelöscht: " + p.name());
            } else {
                confirm = p;
                confirmAt = System.currentTimeMillis();
            }
            return true;
        }
        return false;
    }

    private void commitRename() {
        rename.active = false;
        if (renaming != null) {
            PackManager.rename(renaming.category(), renaming.file(), rename.text);
            renaming = null;
            reload();
            msg("Umbenannt");
        }
    }

    @Override
    public void drop(List<Path> files) {
        String id = cats.get(target).id();
        PackManager.ImportResult r = PackManager.importFiles(id, files);
        reload();
        msg(r.imported() > 0 ? r.imported() + " Pack(s) in \"" + cats.get(target).name() + "\" gespeichert"
                : (r.messages().isEmpty() ? "Nichts importiert" : r.messages().get(0)));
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
        if (!rename.active) return false;
        if (key == 257 || key == 335) {
            commitRename();
            return true;
        }
        if (key == 256) {
            rename.active = false;
            renaming = null;
            return true;
        }
        rename.key(key);
        return true;
    }

    @Override
    public boolean scroll(double mx, double my, double dy) {
        if (!Ui.in(mx, my, x, y, w, h)) return false;
        scrollT -= dy * 30;
        return true;
    }
}
