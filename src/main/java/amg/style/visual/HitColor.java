package amg.style.visual;

import amg.style.AmgStyle;
import amg.style.config.Settings;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

/**
 * Hit Color: ersetzt das rote Treffer-Overlay von Minecraft (obere 8 Zeilen der 16x16-Overlay-Textur).
 * Der Mixin erfasst die OverlayTexture beim Start und aendert die Startfarbe; spaetere Aenderungen
 * werden per Reflection live in die Textur geschrieben. Faellt etwas aus, gilt die Farbe nach dem Neustart.
 */
public final class HitColor {
    private static Object instance;
    private static String status = "Noch nicht angewendet";

    private HitColor() {}

    public static String status() {
        return status;
    }

    /** Aufruf aus dem Mixin, sobald die OverlayTexture erzeugt wurde. */
    public static void capture(Object overlayTexture) {
        instance = overlayTexture;
    }

    private static int alpha() {
        return Settings.hitCustom ? Math.round(255 * Settings.hitStrength / 100f) : 178;
    }

    private static int rgb() {
        return Settings.hitCustom ? Settings.hitColor & 0xFFFFFF : 0xFF0000;
    }

    public static int argb() {
        return (alpha() << 24) | rgb();
    }

    public static int abgr() {
        int c = rgb();
        return (alpha() << 24) | ((c & 0xFF) << 16) | (c & 0xFF00) | ((c >> 16) & 0xFF);
    }

    /** Mixin-Hilfe: Startfarbe im ABGR-Format (aeltere NativeImage-Schreibweise). */
    public static int initAbgr(int original) {
        return Settings.hitCustom ? abgr() : original;
    }

    /** Mixin-Hilfe: Startfarbe im ARGB-Format. */
    public static int initArgb(int original) {
        return Settings.hitCustom ? argb() : original;
    }

    public static void apply() {
        if (instance == null) {
            status = "Wirkt nach dem nächsten Start (Overlay noch nicht erfasst)";
            return;
        }
        try {
            Field fld = instance.getClass().getDeclaredField("texture");
            fld.setAccessible(true);
            Object tex = fld.get(instance);
            Object img = tex.getClass().getMethod("getPixels").invoke(tex);
            Method set;
            int value;
            try {
                set = img.getClass().getMethod("setPixel", int.class, int.class, int.class);
                value = argb();
            } catch (NoSuchMethodException e) {
                try {
                    set = img.getClass().getMethod("setPixelABGR", int.class, int.class, int.class);
                } catch (NoSuchMethodException e2) {
                    set = img.getClass().getMethod("setPixelRGBA", int.class, int.class, int.class);
                }
                value = abgr();
            }
            for (int y = 0; y < 8; y++) for (int x = 0; x < 16; x++) set.invoke(img, x, y, value);
            tex.getClass().getMethod("upload").invoke(tex);
            status = Settings.hitCustom ? "Live aktualisiert" : "Vanilla-Farbe aktiv";
        } catch (Throwable t) {
            status = "Wirkt nach dem nächsten Start (Live-Update nicht möglich)";
            AmgStyle.LOG.warn("Hit Color Live-Update fehlgeschlagen: {}", t.toString());
        }
    }

    /** Auch fuer Tests: Farbformate. */
    static int unused() {
        return 0;
    }
}
