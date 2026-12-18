package amg.style.gui.page;

import amg.style.render.Icons;
import amg.style.render.Icons.Bitmap;
import amg.style.render.Ui;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;

import java.util.List;

/** Seite fuer Funktionen, die technisch nicht umgesetzt sind. Erklaert klar den Grund. */
public final class InfoPage implements Page {
    private final String title;
    private final String[] paragraphs;
    private int x, y, w, h;
    private List<String> lines;
    private int lastW = -1;

    private InfoPage(String title, String... paragraphs) {
        this.title = title;
        this.paragraphs = paragraphs;
    }

    public static InfoPage hitboxes() {
        return new InfoPage("Hitboxen",
                "STATUS: In dieser Version nicht umgesetzt.",
                "Grund: Eigene Hitbox-Farben oder -Formen müssen im Render-Code von Minecraft 26.2 eingreifen (Mixin). Diese Stelle konnte ohne die Minecraft-Quellen nicht sicher geprüft werden. Ein falscher Eingriff würde das Spiel beim Start abstürzen lassen.",
                "Was stattdessen geht: Die normale Minecraft-Hitbox-Anzeige bleibt unverändert (F3 + B).",
                "Geplant für eine spätere Version, sobald der Build gegen 26.2 geprüft ist.");
    }

    @Override
    public void bounds(int x, int y, int w, int h) {
        this.x = x;
        this.y = y;
        this.w = w;
        this.h = h;
    }

    @Override
    public void render(GuiGraphicsExtractor g, Font f, int mx, int my) {
        Ui.text(g, f, title, x, y + 2, Ui.WHITE);
        Ui.rrect(g, x, y + 24, w, Math.min(h - 24, 190), 0x55000000);
        Ui.border(g, x, y + 24, w, Math.min(h - 24, 190), 0xFF3A3A44);
        Icons.draw(g, Bitmap.BOX, Icons.WHITE, x + 14, y + 38, 4);
        if (lines == null || lastW != w) {
            lines = new java.util.ArrayList<>();
            for (String p : paragraphs) {
                lines.addAll(Ui.wrap(f, p, w - 80));
                lines.add("");
            }
            lastW = w;
        }
        int ly = y + 36;
        for (int i = 0; i < lines.size(); i++) {
            Ui.text(g, f, lines.get(i), x + 56, ly + i * 11, i == 0 ? Ui.GOLD_L : Ui.GRAY);
        }
    }

    @Override
    public boolean click(double mx, double my, int btn, boolean dbl) {
        return false;
    }
}
