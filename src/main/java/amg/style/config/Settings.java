package amg.style.config;

import amg.style.AmgStyle;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

/** Alle Einstellungen. Werden in config/amgstyle/settings.properties gespeichert. */
public final class Settings {
    public static final String[] HUD_IDS = {"fps", "cps", "coords", "armor"};
    public static final String[] HUD_NAMES = {"FPS Anzeige", "CPS Anzeige", "Koordinaten", "Armor HUD"};
    private static final int[] HUD_DEF_X = {6, 6, 6, 6};
    private static final int[] HUD_DEF_Y = {6, 24, 42, 66};
    public static final String[] STYLE_NAMES = {"Neu", "Pur", "Clean"};
    public static final String[] SIZE_NAMES = {"Klein", "Mittel", "Groß"};
    public static final String[] SPEED_NAMES = {"Langsam", "Normal", "Schnell"};
    public static final int[] DETAILS = {8, 12, 16};

    // GUI
    public static boolean animations = true;
    public static int animSpeed = 1;
    public static int guiStyle = 0;
    public static int panelSize = 1;
    public static boolean fpsOverlay = true;
    // Performance
    public static int previewDetail = 12;
    public static int cacheSize = 96;
    // HUD
    public static boolean hudEnabled = true;
    public static boolean hudBackground = true;
    public static boolean hudShadow = true;
    public static int hudColor = 0xFFFFFFFF;
    public static boolean[] hudOn = {true, false, false, false};
    public static int[] hudX = HUD_DEF_X.clone();
    public static int[] hudY = HUD_DEF_Y.clone();
    // Visuals
    public static boolean hitCustom = false;
    public static int hitColor = 0xFFFF0000;
    public static int hitIndex = 0;
    public static int hitStrength = 70;
    public static String deathEffect = "none";
    public static String hitParticle = "none";
    public static int effectAmount = 12;

    private static Path file;

    private Settings() {}

    public static void init(Path dir) {
        file = dir.resolve("settings.properties");
        load();
    }

    public static void load() {
        if (file == null || !Files.isRegularFile(file)) return;
        Properties p = new Properties();
        try (Reader r = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
            p.load(r);
        } catch (IOException e) {
            AmgStyle.LOG.warn("Einstellungen konnten nicht gelesen werden", e);
            return;
        }
        animations = bool(p, "animations", animations);
        animSpeed = num(p, "animSpeed", animSpeed, 0, 2);
        guiStyle = num(p, "guiStyle", guiStyle, 0, 2);
        panelSize = num(p, "panelSize", panelSize, 0, 2);
        fpsOverlay = bool(p, "fpsOverlay", fpsOverlay);
        previewDetail = num(p, "previewDetail", previewDetail, 8, 16);
        cacheSize = num(p, "cacheSize", cacheSize, 16, 512);
        hudEnabled = bool(p, "hudEnabled", hudEnabled);
        hudBackground = bool(p, "hudBackground", hudBackground);
        hudShadow = bool(p, "hudShadow", hudShadow);
        hudColor = (int) Long.parseLong(p.getProperty("hudColor", Long.toString(hudColor & 0xFFFFFFFFL)));
        for (int i = 0; i < HUD_IDS.length; i++) {
            hudOn[i] = bool(p, "hud." + HUD_IDS[i] + ".on", hudOn[i]);
            hudX[i] = num(p, "hud." + HUD_IDS[i] + ".x", hudX[i], 0, 4000);
            hudY[i] = num(p, "hud." + HUD_IDS[i] + ".y", hudY[i], 0, 4000);
        }
        hitCustom = bool(p, "hitCustom", hitCustom);
        hitColor = (int) Long.parseLong(p.getProperty("hitColor", Long.toString(hitColor & 0xFFFFFFFFL)));
        hitIndex = num(p, "hitIndex", hitIndex, 0, 11);
        hitStrength = num(p, "hitStrength", hitStrength, 10, 100);
        deathEffect = p.getProperty("deathEffect", deathEffect);
        hitParticle = p.getProperty("hitParticle", hitParticle);
        effectAmount = num(p, "effectAmount", effectAmount, 1, 40);
    }

    public static void save() {
        if (file == null) return;
        Properties p = new Properties();
        p.setProperty("animations", Boolean.toString(animations));
        p.setProperty("animSpeed", Integer.toString(animSpeed));
        p.setProperty("guiStyle", Integer.toString(guiStyle));
        p.setProperty("panelSize", Integer.toString(panelSize));
        p.setProperty("fpsOverlay", Boolean.toString(fpsOverlay));
        p.setProperty("previewDetail", Integer.toString(previewDetail));
        p.setProperty("cacheSize", Integer.toString(cacheSize));
        p.setProperty("hudEnabled", Boolean.toString(hudEnabled));
        p.setProperty("hudBackground", Boolean.toString(hudBackground));
        p.setProperty("hudShadow", Boolean.toString(hudShadow));
        p.setProperty("hudColor", Long.toString(hudColor & 0xFFFFFFFFL));
        for (int i = 0; i < HUD_IDS.length; i++) {
            p.setProperty("hud." + HUD_IDS[i] + ".on", Boolean.toString(hudOn[i]));
            p.setProperty("hud." + HUD_IDS[i] + ".x", Integer.toString(hudX[i]));
            p.setProperty("hud." + HUD_IDS[i] + ".y", Integer.toString(hudY[i]));
        }
        p.setProperty("hitCustom", Boolean.toString(hitCustom));
        p.setProperty("hitColor", Long.toString(hitColor & 0xFFFFFFFFL));
        p.setProperty("hitIndex", Integer.toString(hitIndex));
        p.setProperty("hitStrength", Integer.toString(hitStrength));
        p.setProperty("deathEffect", deathEffect);
        p.setProperty("hitParticle", hitParticle);
        p.setProperty("effectAmount", Integer.toString(effectAmount));
        try {
            Files.createDirectories(file.getParent());
            try (Writer w = Files.newBufferedWriter(file, StandardCharsets.UTF_8)) {
                p.store(w, "AMG Style");
            }
        } catch (IOException e) {
            AmgStyle.LOG.warn("Einstellungen konnten nicht gespeichert werden", e);
        }
    }

    public static void resetHud() {
        hudEnabled = true;
        hudBackground = true;
        hudShadow = true;
        hudColor = 0xFFFFFFFF;
        hudOn = new boolean[]{true, false, false, false};
        hudX = HUD_DEF_X.clone();
        hudY = HUD_DEF_Y.clone();
    }

    public static void resetHudPositions() {
        hudX = HUD_DEF_X.clone();
        hudY = HUD_DEF_Y.clone();
    }

    public static void resetVisuals() {
        hitCustom = false;
        hitColor = 0xFFFF0000;
        hitIndex = 0;
        hitStrength = 70;
        deathEffect = "none";
        hitParticle = "none";
        effectAmount = 12;
    }

    public static void resetGui() {
        animations = true;
        animSpeed = 1;
        guiStyle = 0;
        panelSize = 1;
        fpsOverlay = true;
        previewDetail = 12;
        cacheSize = 96;
    }

    private static boolean bool(Properties p, String k, boolean d) {
        String v = p.getProperty(k);
        return v == null ? d : Boolean.parseBoolean(v);
    }

    private static int num(Properties p, String k, int d, int min, int max) {
        try {
            int v = Integer.parseInt(p.getProperty(k, Integer.toString(d)).trim());
            return Math.max(min, Math.min(max, v));
        } catch (NumberFormatException e) {
            return d;
        }
    }
}
