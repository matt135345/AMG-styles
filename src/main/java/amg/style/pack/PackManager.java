package amg.style.pack;

import amg.style.AmgStyle;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Properties;
import java.util.stream.Stream;

/**
 * Verwaltet importierte Packs dauerhaft auf der Festplatte:
 * config/amgstyle/packs/&lt;kategorie&gt;/*.zip, Namen/Favoriten/Aktiv-Status und die gewaehlten Styles in packs.properties.
 */
public final class PackManager {
    private static Path dir;
    private static Path packsDir;
    private static Path metaFile;
    private static final Properties META = new Properties();

    private PackManager() {}

    public static void init() {
        initAt(FabricLoader.getInstance().getConfigDir().resolve("amgstyle"));
    }

    /** Auch fuer Tests mit eigenem Ordner. */
    public static void initAt(Path d) {
        dir = d;
        packsDir = d.resolve("packs");
        metaFile = d.resolve("packs.properties");
        META.clear();
        try {
            Files.createDirectories(packsDir);
            if (Files.isRegularFile(metaFile)) {
                try (Reader r = Files.newBufferedReader(metaFile, StandardCharsets.UTF_8)) {
                    META.load(r);
                }
            }
        } catch (IOException e) {
            AmgStyle.LOG.warn("Pack-Verwaltung konnte nicht initialisiert werden", e);
        }
    }

    public static Path dir() {
        return dir;
    }

    public static Path packsDir() {
        return packsDir;
    }

    public static Path file(String cat, String file) {
        return packsDir.resolve(cat).resolve(file);
    }

    // ---------- Lesen ----------

    public static List<PackInfo> list(String cat) {
        List<PackInfo> out = new ArrayList<>();
        Path d = packsDir.resolve(cat);
        if (!Files.isDirectory(d)) return out;
        try (Stream<Path> s = Files.list(d)) {
            s.filter(p -> p.getFileName().toString().toLowerCase().endsWith(".zip")).forEach(p -> {
                String f = p.getFileName().toString();
                long size = 0;
                try {
                    size = Files.size(p);
                } catch (IOException ignored) {
                }
                String key = cat + "/" + f;
                out.add(new PackInfo(cat, f, META.getProperty(key + ".name", baseName(f)),
                        Boolean.parseBoolean(META.getProperty(key + ".enabled", "true")),
                        Boolean.parseBoolean(META.getProperty(key + ".fav", "false")), size));
            });
        } catch (IOException e) {
            AmgStyle.LOG.warn("Packs konnten nicht gelistet werden", e);
        }
        out.sort(Comparator.comparing((PackInfo p) -> p.name().toLowerCase()));
        return out;
    }

    public static PackInfo find(String cat, String file) {
        if (file == null) return null;
        for (PackInfo p : list(cat)) if (p.file().equals(file)) return p;
        return null;
    }

    public static int count(String cat) {
        return list(cat).size();
    }

    /** Gewaehlte Datei der Kategorie oder null (= Standard). */
    public static String selected(String cat) {
        String f = META.getProperty("sel." + cat);
        if (f == null || f.isEmpty()) return null;
        PackInfo p = find(cat, f);
        return p != null && p.enabled() ? f : null;
    }

    public static int selectedCount() {
        int n = 0;
        for (String k : META.stringPropertyNames()) {
            if (k.startsWith("sel.")) {
                String c = k.substring(4);
                if (selected(c) != null) n++;
            }
        }
        return n;
    }

    /** Alle aktuell gewaehlten Packs in stabiler Reihenfolge: Kategorie -> Datei. */
    public static java.util.Map<String, String> allSelected() {
        java.util.Map<String, String> m = new java.util.TreeMap<>();
        for (String k : META.stringPropertyNames()) {
            if (k.startsWith("sel.")) {
                String c = k.substring(4);
                String f = selected(c);
                if (f != null) m.put(c, f);
            }
        }
        return m;
    }

    // ---------- Aendern ----------

    public static void select(String cat, String file) {
        if (file == null) META.remove("sel." + cat);
        else META.setProperty("sel." + cat, file);
        save();
    }

    public static void clearAllSelections() {
        List<String> keys = new ArrayList<>();
        for (String k : META.stringPropertyNames()) if (k.startsWith("sel.")) keys.add(k);
        keys.forEach(META::remove);
        save();
    }

    public static void setEnabled(String cat, String file, boolean on) {
        META.setProperty(cat + "/" + file + ".enabled", Boolean.toString(on));
        if (!on && file.equals(META.getProperty("sel." + cat))) META.remove("sel." + cat);
        save();
    }

    public static void setFavorite(String cat, String file, boolean fav) {
        META.setProperty(cat + "/" + file + ".fav", Boolean.toString(fav));
        save();
    }

    public static void rename(String cat, String file, String newName) {
        String n = newName == null ? "" : newName.trim();
        if (n.isEmpty()) META.remove(cat + "/" + file + ".name");
        else META.setProperty(cat + "/" + file + ".name", n);
        save();
    }

    public static void delete(String cat, String file) {
        try {
            Files.deleteIfExists(file(cat, file));
        } catch (IOException e) {
            AmgStyle.LOG.warn("Pack konnte nicht geloescht werden", e);
        }
        String key = cat + "/" + file;
        META.remove(key + ".name");
        META.remove(key + ".enabled");
        META.remove(key + ".fav");
        if (file.equals(META.getProperty("sel." + cat))) META.remove("sel." + cat);
        save();
    }

    // ---------- Import ----------

    public record ImportResult(int imported, List<String> messages) {}

    public static ImportResult importFiles(String cat, List<Path> files) {
        List<String> msgs = new ArrayList<>();
        int ok = 0;
        for (Path p : files) {
            String err = PackValidator.validate(p);
            if (err != null) {
                msgs.add(err);
                continue;
            }
            try {
                Path target = uniqueTarget(cat, p.getFileName().toString());
                Files.createDirectories(target.getParent());
                Files.copy(p, target, StandardCopyOption.COPY_ATTRIBUTES);
                ok++;
                msgs.add("Importiert: " + baseName(target.getFileName().toString()));
            } catch (IOException e) {
                msgs.add("Import fehlgeschlagen (" + p.getFileName() + "): " + e.getMessage());
            }
        }
        return new ImportResult(ok, msgs);
    }

    private static Path uniqueTarget(String cat, String original) {
        String clean = original.replaceAll("[^A-Za-z0-9._ -]", "_");
        Path t = packsDir.resolve(cat).resolve(clean);
        int i = 2;
        String base = baseName(clean);
        while (Files.exists(t)) t = packsDir.resolve(cat).resolve(base + "_" + (i++) + ".zip");
        return t;
    }

    public static String baseName(String file) {
        return file.toLowerCase().endsWith(".zip") ? file.substring(0, file.length() - 4) : file;
    }

    private static void save() {
        if (metaFile == null) return;
        try {
            Files.createDirectories(dir);
            try (Writer w = Files.newBufferedWriter(metaFile, StandardCharsets.UTF_8)) {
                META.store(w, "AMG Style Packs");
            }
        } catch (IOException e) {
            AmgStyle.LOG.warn("packs.properties konnte nicht gespeichert werden", e);
        }
    }
}
