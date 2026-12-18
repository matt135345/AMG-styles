package amg.style.texture;

import amg.style.AmgStyle;
import amg.style.pack.PackManager;
import amg.style.pack.PackValidator;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.server.packs.repository.PackRepository;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Enumeration;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

/**
 * Baut aus den gewaehlten Packs ein einziges Ordner-Resourcepack (resourcepacks/amgstyle_active),
 * aktiviert es an hoechster Prioritaet und laedt Ressourcen nur neu, wenn sich die Auswahl geaendert hat.
 */
public final class PackApplier {
    public static final String FOLDER = "amgstyle_active";
    public static final String PACK_ID = "file/" + FOLDER;
    private static final String PACK_MCMETA =
            "{\"pack\":{\"description\":\"AMG Style - aktive Styles\",\"min_format\":65,\"max_format\":999}}";

    private PackApplier() {}

    private static Path folder() {
        return FabricLoader.getInstance().getGameDir().resolve("resourcepacks").resolve(FOLDER);
    }

    private static Path sigFile() {
        return PackManager.dir().resolve("applied.sig");
    }

    /** Signatur der Auswahl: aendert sich bei anderer Auswahl oder geaenderter Datei. */
    public static String signature(Map<String, String> sel) {
        StringBuilder sb = new StringBuilder();
        for (Map.Entry<String, String> e : sel.entrySet()) {
            Path f = PackManager.file(e.getKey(), e.getValue());
            long size = 0, mod = 0;
            try {
                size = Files.size(f);
                mod = Files.getLastModifiedTime(f).toMillis();
            } catch (IOException ignored) {
            }
            sb.append(e.getKey()).append('=').append(e.getValue()).append(':').append(size).append(':').append(mod).append(';');
        }
        return sb.toString();
    }

    /** Beim Start: Ordner-Pack neu erzeugen, falls er fehlt oder nicht zur Auswahl passt (nur Dateizugriff). */
    public static void rebuildIfNeeded() {
        try {
            Map<String, String> sel = PackManager.allSelected();
            Path out = folder();
            if (sel.isEmpty()) {
                if (Files.exists(out)) deleteTree(out);
                Files.deleteIfExists(sigFile());
                return;
            }
            String sig = signature(sel);
            if (Files.isDirectory(out) && sig.equals(readSig())) return;
            buildFolder(sel, out);
            writeSig(sig);
        } catch (Exception e) {
            AmgStyle.LOG.warn("Aktives Pack konnte beim Start nicht erzeugt werden", e);
        }
    }

    /** Nach dem Spielstart: Pack in der Auswahlliste sicherstellen (hoechste Prioritaet). */
    public static void ensureEnabledAtStartup() {
        Minecraft mc = Minecraft.getInstance();
        Map<String, String> sel = PackManager.allSelected();
        PackRepository repo = mc.getResourcePackRepository();
        boolean has = repo.getSelectedIds().contains(PACK_ID);
        if (sel.isEmpty() && !has) return;
        if (!sel.isEmpty() && has) return;
        setActive(mc, !sel.isEmpty());
    }

    /**
     * Wendet die aktuelle Auswahl an.
     * @return Statusmeldung fuer das GUI
     */
    public static String apply() {
        Map<String, String> sel = PackManager.allSelected();
        String sig = signature(sel);
        try {
            Path out = folder();
            if (sel.isEmpty()) {
                boolean was = Files.exists(out);
                setActive(Minecraft.getInstance(), false);
                if (was) deleteTree(out);
                Files.deleteIfExists(sigFile());
                return "Standard-Texturen aktiv";
            }
            if (Files.isDirectory(out) && sig.equals(readSig())
                    && Minecraft.getInstance().getResourcePackRepository().getSelectedIds().contains(PACK_ID)) {
                return "Bereits angewendet";
            }
            buildFolder(sel, out);
            writeSig(sig);
            setActive(Minecraft.getInstance(), true);
            return "Angewendet (" + sel.size() + " aktiv)";
        } catch (Exception e) {
            AmgStyle.LOG.warn("Anwenden fehlgeschlagen", e);
            return "Fehler beim Anwenden: " + e.getMessage();
        }
    }

    /** Merged assets/** aller gewaehlten Packs nach {@code out}. Spaetere Kategorien ueberschreiben fruehere. */
    public static void buildFolder(Map<String, String> sel, Path out) throws IOException {
        if (Files.exists(out)) deleteTree(out);
        Files.createDirectories(out);
        Files.writeString(out.resolve("pack.mcmeta"), PACK_MCMETA, StandardCharsets.UTF_8);
        for (Map.Entry<String, String> e : sel.entrySet()) {
            Path zip = PackManager.file(e.getKey(), e.getValue());
            if (!Files.isRegularFile(zip)) continue;
            try (ZipFile zf = new ZipFile(zip.toFile())) {
                Enumeration<? extends ZipEntry> en = zf.entries();
                while (en.hasMoreElements()) {
                    ZipEntry ze = en.nextElement();
                    if (ze.isDirectory()) continue;
                    String n = ze.getName().replace('\\', '/');
                    int i = PackValidator.assetsIndex(n);
                    if (i < 0) continue;
                    Path t = out.resolve(n.substring(i)).normalize();
                    if (!t.startsWith(out)) continue;
                    Files.createDirectories(t.getParent());
                    try (InputStream in = zf.getInputStream(ze)) {
                        Files.copy(in, t, StandardCopyOption.REPLACE_EXISTING);
                    }
                }
            }
        }
    }

    private static void setActive(Minecraft mc, boolean on) {
        mc.execute(() -> {
            PackRepository repo = mc.getResourcePackRepository();
            repo.reload();
            List<String> ids = new ArrayList<>(repo.getSelectedIds());
            boolean has = ids.contains(PACK_ID);
            if (on && !has) {
                ids.add(PACK_ID); // am Ende der Liste = hoechste Prioritaet
                repo.setSelected(ids);
                mc.options.updateResourcePacks(repo); // speichert die Auswahl und laedt Ressourcen neu
            } else if (on) {
                mc.reloadResourcePacks();
            } else if (has) {
                ids.remove(PACK_ID);
                repo.setSelected(ids);
                mc.options.updateResourcePacks(repo);
            }
        });
    }

    private static String readSig() {
        try {
            return Files.isRegularFile(sigFile()) ? Files.readString(sigFile(), StandardCharsets.UTF_8) : "";
        } catch (IOException e) {
            return "";
        }
    }

    private static void writeSig(String s) throws IOException {
        Files.createDirectories(PackManager.dir());
        Files.writeString(sigFile(), s, StandardCharsets.UTF_8);
    }

    private static void deleteTree(Path p) throws IOException {
        try (Stream<Path> w = Files.walk(p)) {
            for (Path x : w.sorted(Comparator.reverseOrder()).toList()) Files.delete(x);
        }
    }
}
