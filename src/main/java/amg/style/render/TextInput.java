package amg.style.render;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;

/** Einfaches Textfeld ohne Minecraft-Widget (spart Objekte und Layout-Code). */
public final class TextInput {
    public String text = "";
    public boolean active;
    public int max = 32;
    public int x, y, w, h;

    public boolean typed(int codepoint) {
        if (!active) return false;
        if (codepoint >= 32 && text.length() < max) text += new String(Character.toChars(codepoint));
        return true;
    }

    /** Gibt true zurueck, wenn die Taste verbraucht wurde. */
    public boolean key(int key) {
        if (!active) return false;
        if (key == 259 && !text.isEmpty()) text = text.substring(0, text.length() - 1);
        else if (key == 257 || key == 335 || key == 256) active = false;
        return true;
    }

    public boolean click(double mx, double my) {
        active = Ui.in(mx, my, x, y, w, h);
        return active;
    }

    public void draw(GuiGraphicsExtractor g, Font f, int x, int y, int w, int h, String hint) {
        this.x = x;
        this.y = y;
        this.w = w;
        this.h = h;
        Ui.rect(g, x, y, w, h, 0xCC000000);
        Ui.border(g, x, y, w, h, active ? Ui.GOLD : 0xFF4A4A56);
        String shown = text;
        while (shown.length() > 1 && f.width(shown) > w - 14) shown = shown.substring(1);
        if (text.isEmpty() && !active) {
            Ui.text(g, f, hint, x + 8, y + (h - 8) / 2, Ui.DIM);
        } else {
            Ui.text(g, f, shown, x + 6, y + (h - 8) / 2, Ui.WHITE);
            if (active && ((int) (Anim.time * 2) & 1) == 0) Ui.rect(g, x + 7 + f.width(shown), y + 4, 1, h - 8, Ui.GOLD);
        }
    }
}
