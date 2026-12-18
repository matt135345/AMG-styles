package amg.style.pack;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Enumeration;
import java.util.zip.ZipEntry;
import java.util.zip.ZipException;
import java.util.zip.ZipFile;

/** Prueft ZIP-Dateien auf eine gueltige Resource-Pack-Struktur und liefert verstaendliche Fehlertexte. */
public final class PackValidator {
    public static final long MAX_SIZE = 1024L * 1024 * 1024;
    public static final long MAX_UNPACKED = 3L * 1024 * 1024 * 1024;

    private PackValidator() {}

    /** @return null, wenn das Pack gueltig ist, sonst eine Fehlermeldung. */
    public static String validate(Path zip) {
        if (zip == null || !Files.isRegularFile(zip)) return "Datei nicht gefunden.";
        String name = zip.getFileName().toString();
        if (!name.toLowerCase().endsWith(".zip")) return "\"" + name + "\" ist keine ZIP-Datei.";
        try {
            long size = Files.size(zip);
            if (size == 0) return "\"" + name + "\" ist leer.";
            if (size > MAX_SIZE) return "\"" + name + "\" ist zu gross (max. 1 GB).";
        } catch (IOException e) {
            return "\"" + name + "\" kann nicht gelesen werden.";
        }
        try (ZipFile zf = new ZipFile(zip.toFile())) {
            boolean hasAssets = false;
            boolean hasMeta = false;
            long unpacked = 0;
            Enumeration<? extends ZipEntry> en = zf.entries();
            while (en.hasMoreElements()) {
                ZipEntry e = en.nextElement();
                String n = e.getName().replace('\\', '/');
                if (n.startsWith("/") || n.contains("../")) {
                    return "\"" + name + "\" enthaelt unsichere Pfade und wird abgelehnt.";
                }
                if (e.getSize() > 0) unpacked += e.getSize();
                if (e.isDirectory()) continue;
                if (assetsIndex(n) >= 0) hasAssets = true;
                if (n.equals("pack.mcmeta") || n.matches("[^/]+/pack\\.mcmeta")) hasMeta = true;
            }
            if (unpacked > MAX_UNPACKED) return "\"" + name + "\" ist entpackt zu gross.";
            if (!hasAssets) {
                return "\"" + name + "\" ist kein Resource-Pack: der Ordner \"assets\" fehlt (auch nicht in einem Unterordner).";
            }
            if (!hasMeta) {
                return "\"" + name + "\" hat keine pack.mcmeta. Bitte ein vollstaendiges Resource-Pack verwenden.";
            }
            return null;
        } catch (ZipException e) {
            return "\"" + name + "\" ist keine gueltige oder eine beschaedigte ZIP-Datei.";
        } catch (IOException e) {
            return "\"" + name + "\" kann nicht gelesen werden: " + e.getMessage();
        }
    }

    /** Position von "assets/" am Anfang oder nach genau einem Wurzelordner, sonst -1. */
    public static int assetsIndex(String entryName) {
        if (entryName.startsWith("assets/")) return 0;
        int slash = entryName.indexOf('/');
        if (slash > 0 && entryName.startsWith("assets/", slash + 1)) return slash + 1;
        return -1;
    }
}
