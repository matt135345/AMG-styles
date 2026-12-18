package amg.style.texture;

import amg.style.AmgStyle;
import amg.style.config.Settings;
import amg.style.pack.PackManager;
import amg.style.pack.PackValidator;
import net.minecraft.client.gui.GuiGraphicsExtractor;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.InputStream;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

/**
 * Vorschaubilder der Packs. Statt GPU-Texturen wird ein kleines Pixelraster (zu Streifen zusammengefasst)
 * im Speicher gehalten und mit fill() gezeichnet. LRU-Cache, hoechstens wenige Builds pro Frame.
 */
public final class PreviewCache {
    /** rects = [x, y, w, h, argb] * n im Raster der Groesse {@code n}. */
    public record Preview(int n, int[] rects) {
        public boolean empty() {
            return rects.length == 0;
        }
    }

    private static final Preview NONE = new Preview(1, new int[0]);
    private static final Map<String, Preview> CACHE = new LinkedHashMap<>(64, 0.75f, true);
    private static int budget = 2;

    private PreviewCache() {}

    public static void newFrame() {
        budget = 2;
    }

    public static void clear() {
        CACHE.clear();
    }

    public static void invalidate(String cat, String file) {
        CACHE.keySet().removeIf(k -> k.startsWith(cat + "/" + file + "@"));
    }

    /** null = noch nicht erzeugt (kommt in einem spaeteren Frame). */
    public static Preview get(String cat, String file, String[] candidates) {
        int n = Settings.previewDetail;
        String key = cat + "/" + file + "@" + n;
        Preview p = CACHE.get(key);
        if (p != null) return p;
        if (budget <= 0) return null;
        budget--;
        p = build(PackManager.file(cat, file), candidates, n);
        CACHE.put(key, p);
        while (CACHE.size() > Settings.cacheSize) {
            String eldest = CACHE.keySet().iterator().next();
            CACHE.remove(eldest);
        }
        return p;
    }

    public static Preview build(Path zip, String[] candidates, int n) {
        try (ZipFile zf = new ZipFile(zip.toFile())) {
            List<String> names = new ArrayList<>();
            var en = zf.entries();
            while (en.hasMoreElements()) {
                ZipEntry e = en.nextElement();
                if (!e.isDirectory()) names.add(e.getName().replace('\\', '/'));
            }
            String found = null;
            for (String c : candidates) {
                for (String nm : names) {
                    if (PackValidator.assetsIndex(nm) >= 0 && nm.endsWith("/minecraft/" + c)) {
                        found = nm;
                        break;
                    }
                }
                if (found != null) break;
            }
            if (found == null) {
                for (String nm : names) {
                    if (nm.equals("pack.png") || nm.matches("[^/]+/pack\\.png")) {
                        found = nm;
                        break;
                    }
                }
            }
            if (found == null) {
                for (String nm : names) {
                    if (nm.toLowerCase().endsWith(".png") && nm.contains("/textures/")) {
                        found = nm;
                        break;
                    }
                }
            }
            if (found == null) return NONE;
            ZipEntry ze = zf.getEntry(found);
            try (InputStream in = zf.getInputStream(ze)) {
                BufferedImage img = ImageIO.read(in);
                return img == null ? NONE : raster(img, n);
            }
        } catch (Exception e) {
            AmgStyle.LOG.debug("Vorschau nicht erzeugt: {}", e.toString());
            return NONE;
        }
    }

    static Preview raster(BufferedImage img, int n) {
        int w = img.getWidth(), h = img.getHeight();
        int sh = h > w ? w : h; // animierte Texturen: nur das erste Bild
        double scale = Math.max(w, sh) / (double) n;
        int gw = Math.max(1, Math.min(n, (int) Math.ceil(w / scale)));
        int gh = Math.max(1, Math.min(n, (int) Math.ceil(sh / scale)));
        int ox = (n - gw) / 2, oy = (n - gh) / 2;
        List<Integer> out = new ArrayList<>();
        for (int gy = 0; gy < gh; gy++) {
            int gx = 0;
            while (gx < gw) {
                int c = sample(img, gx, gy, scale, w, sh);
                if (c == 0) {
                    gx++;
                    continue;
                }
                int e = gx;
                while (e + 1 < gw && sample(img, e + 1, gy, scale, w, sh) == c) e++;
                out.add(ox + gx);
                out.add(oy + gy);
                out.add(e - gx + 1);
                out.add(1);
                out.add(c);
                gx = e + 1;
            }
        }
        int[] arr = new int[out.size()];
        for (int i = 0; i < arr.length; i++) arr[i] = out.get(i);
        return new Preview(n, arr);
    }

    private static int sample(BufferedImage img, int gx, int gy, double scale, int w, int h) {
        int px = Math.min(w - 1, (int) ((gx + 0.5) * scale));
        int py = Math.min(h - 1, (int) ((gy + 0.5) * scale));
        int argb = img.getRGB(px, py);
        if (((argb >>> 24) & 255) < 40) return 0;
        return 0xFF000000 | (argb & 0xFFFFFF);
    }

    /** Zeichnet die Vorschau in ein size x size grosses Feld. */
    public static void draw(GuiGraphicsExtractor g, Preview p, int x, int y, int size) {
        if (p == null || p.empty()) return;
        int cell = Math.max(1, size / p.n());
        int off = (size - cell * p.n()) / 2;
        int[] r = p.rects();
        for (int i = 0; i < r.length; i += 5) {
            amg.style.render.Ui.rect(g, x + off + r[i] * cell, y + off + r[i + 1] * cell, r[i + 2] * cell, r[i + 3] * cell, r[i + 4]);
        }
    }
}
