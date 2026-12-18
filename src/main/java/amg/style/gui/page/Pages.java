package amg.style.gui.page;

import amg.style.config.Settings;
import amg.style.gui.Registry;
import amg.style.gui.HudEditScreen;
import amg.style.hud.HudManager;
import amg.style.pack.PackInfo;
import amg.style.pack.PackManager;
import amg.style.render.Ui;
import amg.style.texture.PackApplier;
import amg.style.texture.PreviewCache;
import net.minecraft.client.Minecraft;

/** Fertige Formular-Seiten fuer HUD, Utility und Settings. */
public final class Pages {
    private static final int[] HUD_COLORS = {0xFFFFFFFF, 0xFFFFD34D, 0xFF3DDC97, 0xFF4FC3F7, 0xFFFF7AC8, 0xFFFF6B6B, 0xFFB388FF, 0xFF9E9E9E};
    private static final int[] CACHE_SIZES = {48, 96, 192, 384};

    private Pages() {}

    // ---------- HUD ----------

    public static Page customHud() {
        FormPage p = new FormPage("Custom HUD", "Gilt für alle HUD-Anzeigen im Spiel");
        p.add(FormPage.toggle("HUD aktiv", "Schaltet alle AMG-HUD-Anzeigen gemeinsam ein oder aus",
                () -> Settings.hudEnabled, v -> {
                    Settings.hudEnabled = v;
                    Settings.save();
                }));
        p.add(FormPage.toggle("Hintergrund", "Halbtransparente Box hinter dem Text",
                () -> Settings.hudBackground, v -> {
                    Settings.hudBackground = v;
                    Settings.save();
                }));
        p.add(FormPage.toggle("Textschatten", "Schatten hinter der HUD-Schrift",
                () -> Settings.hudShadow, v -> {
                    Settings.hudShadow = v;
                    Settings.save();
                }));
        p.add(FormPage.colors("Textfarbe", HUD_COLORS, () -> Settings.hudColor, v -> {
            Settings.hudColor = v;
            Settings.save();
        }));
        p.add(FormPage.button("Positionen bearbeiten", "Elemente per Maus an die gewünschte Stelle ziehen", "Bearbeiten",
                () -> Minecraft.getInstance().gui.setScreen(new HudEditScreen(Minecraft.getInstance().gui.screen()))));
        p.add(FormPage.confirmButton("HUD zurücksetzen", "Setzt Positionen, Farben und Schalter zurück", "Zurücksetzen", () -> {
            Settings.resetHud();
            Settings.save();
        }));
        p.add(FormPage.custom(90, (g, f, x, y, w, mx, my) -> {
            Ui.rrect(g, x, y, w, 86, 0x55000000);
            Ui.text(g, f, "VORSCHAU", x + 8, y + 6, Ui.GOLD);
            HudManager.drawPreviewBlock(g, f, x + 8, y + 20);
        }));
        return p;
    }

    public static Page hudModule(int idx) {
        String name = Settings.HUD_NAMES[idx];
        String[] desc = {
                "Zeigt die aktuellen Bilder pro Sekunde an.",
                "Zeigt Klicks pro Sekunde (links | rechts). Zählt nur im Spiel, nicht in Menüs.",
                "Zeigt deine X-, Y-, Z-Position und die Blickrichtung.",
                "Zeigt die Haltbarkeit von Helm, Brustplatte, Hose und Schuhen in Prozent."
        };
        FormPage p = new FormPage(name, "HUD-Modul");
        p.add(FormPage.toggle(name + " anzeigen", desc[idx], () -> Settings.hudOn[idx], v -> {
            Settings.hudOn[idx] = v;
            Settings.save();
        }));
        p.add(FormPage.button("Position", "Per Maus verschieben", "Bearbeiten",
                () -> Minecraft.getInstance().gui.setScreen(new HudEditScreen(Minecraft.getInstance().gui.screen()))));
        p.add(FormPage.info("Hinweis: Das HUD wird nur angezeigt, wenn \"HUD aktiv\" unter Custom HUD eingeschaltet ist."));
        p.add(FormPage.custom(90, (g, f, x, y, w, mx, my) -> {
            Ui.rrect(g, x, y, w, 86, 0x55000000);
            Ui.text(g, f, "VORSCHAU", x + 8, y + 6, Ui.GOLD);
            HudManager.drawPreviewModule(g, f, idx, x + 8, y + 20);
        }));
        return p;
    }

    // ---------- Utility ----------

    public static Page modules() {
        FormPage p = new FormPage("Einstellungen", "Module-Übersicht (schnell ein- und ausschalten)");
        p.add(FormPage.custom(20, (g, f, x, y, w, mx, my) ->
                Ui.text(g, f, Registry.activeModules() + " / " + Registry.totalModules() + " Module aktiv", x + 4, y + 6, Ui.GOLD_L)));
        for (int i = 0; i < Settings.HUD_IDS.length; i++) {
            final int idx = i;
            p.add(FormPage.toggle(Settings.HUD_NAMES[i], "HUD-Modul", () -> Settings.hudOn[idx], v -> {
                Settings.hudOn[idx] = v;
                Settings.save();
            }));
        }
        p.add(FormPage.toggle("Death Effects", "Partikel beim Tod eines Gegners",
                () -> !"none".equals(Settings.deathEffect), v -> {
                    Settings.deathEffect = v ? "flame" : "none";
                    Settings.save();
                }));
        p.add(FormPage.toggle("Particles", "Partikel bei Treffern",
                () -> !"none".equals(Settings.hitParticle), v -> {
                    Settings.hitParticle = v ? "firework" : "none";
                    Settings.save();
                }));
        p.add(FormPage.toggle("Hit Color", "Eigene Treffer-Farbe", () -> Settings.hitCustom, v -> {
            Settings.hitCustom = v;
            Settings.save();
            amg.style.visual.HitColor.apply();
        }));
        p.add(FormPage.custom(34, (g, f, x, y, w, mx, my) -> {
            Ui.text(g, f, "Aktive Texturepack-Styles: " + PackManager.selectedCount(), x + 4, y + 6, Ui.GRAY);
            Ui.text(g, f, "Einzelne Styles stellst du in der jeweiligen Kategorie ein.", x + 4, y + 18, Ui.DIM);
        }));
        p.add(FormPage.confirmButton("Alle Styles zurücksetzen", "Wieder die Standard-Texturen verwenden", "Zurücksetzen",
                Pages::resetStyles));
        return p;
    }

    // ---------- Settings ----------

    public static Page gui() {
        FormPage p = new FormPage("GUI-Einstellungen", "Aussehen des Menüs");
        p.add(FormPage.choice("Stil", "Farbverlauf des Menüs", Settings.STYLE_NAMES, () -> Settings.guiStyle, v -> {
            Settings.guiStyle = v;
            Settings.save();
        }));
        p.add(FormPage.choice("Menügröße", "Größe des Fensters (passt sich dem Bildschirm an)", Settings.SIZE_NAMES,
                () -> Settings.panelSize, v -> {
                    Settings.panelSize = v;
                    Settings.save();
                }));
        p.add(FormPage.toggle("FPS-Anzeige im Menü", "Zeigt FPS und Menü-Renderzeit unter dem Fenster",
                () -> Settings.fpsOverlay, v -> {
                    Settings.fpsOverlay = v;
                    Settings.save();
                }));
        p.add(FormPage.info("Menü öffnen/schließen: Taste B (änderbar unter Optionen > Steuerung). Esc geht einen Schritt zurück."));
        return p;
    }

    public static Page animations() {
        FormPage p = new FormPage("Animationen", "Weiche Übergänge im Menü");
        p.add(FormPage.toggle("Animationen", "Einblenden, Scrollen, Schalter. Aus = kein Berechnen von Übergängen",
                () -> Settings.animations, v -> {
                    Settings.animations = v;
                    Settings.save();
                }));
        p.add(FormPage.choice("Geschwindigkeit", "Tempo der Übergänge", Settings.SPEED_NAMES, () -> Settings.animSpeed, v -> {
            Settings.animSpeed = v;
            Settings.save();
        }));
        return p;
    }

    public static Page performance() {
        FormPage p = new FormPage("Performance", "Weniger Detail = weniger FPS-Verbrauch im Menü");
        String[] det = {"Niedrig (8)", "Mittel (12)", "Hoch (16)"};
        p.add(FormPage.choice("Vorschau-Detail", "Rastergröße der Pack-Vorschauen", det, () -> {
            for (int i = 0; i < Settings.DETAILS.length; i++) if (Settings.DETAILS[i] == Settings.previewDetail) return i;
            return 1;
        }, v -> {
            Settings.previewDetail = Settings.DETAILS[v];
            Settings.save();
            PreviewCache.clear();
        }));
        String[] cs = {"48 Vorschauen", "96 Vorschauen", "192 Vorschauen", "384 Vorschauen"};
        p.add(FormPage.choice("Vorschau-Cache", "Wie viele Vorschaubilder im Speicher bleiben", cs, () -> {
            for (int i = 0; i < CACHE_SIZES.length; i++) if (CACHE_SIZES[i] == Settings.cacheSize) return i;
            return 1;
        }, v -> {
            Settings.cacheSize = CACHE_SIZES[v];
            Settings.save();
        }));
        p.add(FormPage.button("Cache leeren", "Vorschaubilder werden bei Bedarf neu erzeugt", "Leeren", PreviewCache::clear));
        p.add(FormPage.info("Die Mod läuft im Spiel nur über wenige Ereignisse: HUD zeichnet gecachten Text, Effekte und Hit Color verbrauchen nichts, solange sie aus sind."));
        return p;
    }

    public static Page reset() {
        FormPage p = new FormPage("Reset-Funktion", "Jede Aktion verlangt einen zweiten Klick zur Bestätigung");
        p.add(FormPage.confirmButton("Styles zurücksetzen", "Alle Kategorien wieder auf Standard-Texturen (Packs bleiben gespeichert)", "Zurücksetzen",
                Pages::resetStyles));
        p.add(FormPage.confirmButton("HUD zurücksetzen", "Positionen, Farben und Schalter", "Zurücksetzen", () -> {
            Settings.resetHud();
            Settings.save();
        }));
        p.add(FormPage.confirmButton("Visuals zurücksetzen", "Hit Color, Death Effects, Particles", "Zurücksetzen", () -> {
            Settings.resetVisuals();
            Settings.save();
            amg.style.visual.HitColor.apply();
        }));
        p.add(FormPage.confirmButton("GUI zurücksetzen", "Stil, Größe, Animationen, Performance", "Zurücksetzen", () -> {
            Settings.resetGui();
            Settings.save();
            PreviewCache.clear();
        }));
        p.add(FormPage.confirmButton("ALLE importierten Packs löschen", "Löscht die gespeicherten ZIP-Dateien unwiderruflich", "Alles löschen", () -> {
            for (amg.style.gui.Cat c : Registry.cats()) {
                for (PackInfo i : PackManager.list(c.id())) PackManager.delete(c.id(), i.file());
            }
            PreviewCache.clear();
            PackApplier.apply();
        }));
        return p;
    }

    static void resetStyles() {
        PackManager.clearAllSelections();
        PackApplier.apply();
    }
}
