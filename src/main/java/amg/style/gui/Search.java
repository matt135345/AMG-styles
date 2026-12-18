package amg.style.gui;

import amg.style.gui.Registry.Group;
import amg.style.pack.PackInfo;
import amg.style.pack.PackManager;
import amg.style.render.Icons.Bitmap;

import java.util.ArrayList;
import java.util.List;

/** Globale Suche ueber Seiten und importierte Packs. */
public final class Search {
    public record Hit(String label, String sub, Group group, String pageId, Bitmap icon, int[] pal) {}

    private Search() {}

    public static List<Hit> run(String query) {
        List<Hit> out = new ArrayList<>();
        String q = query == null ? "" : query.trim().toLowerCase();
        if (q.isEmpty()) return out;
        for (Registry.PageDef d : Registry.all()) {
            if (d.title().toLowerCase().contains(q) || d.group().label.toLowerCase().contains(q)
                    || (d.catId() != null && d.catId().contains(q))) {
                out.add(new Hit(d.title(), d.group().label, d.group(), d.id(), d.icon(), d.pal()));
            }
        }
        for (Cat c : Registry.cats()) {
            for (PackInfo p : PackManager.list(c.id())) {
                if (p.name().toLowerCase().contains(q)) {
                    Registry.PageDef pd = Registry.pageForCat(c.id());
                    if (pd != null) out.add(new Hit(p.name(), "Pack · " + c.name(), pd.group(), pd.id(), c.icon(), c.pal()));
                }
            }
        }
        return out;
    }
}
