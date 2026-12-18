package amg.style.gui;

import amg.style.config.Settings;
import amg.style.render.Anim;
import amg.style.render.Icons;
import amg.style.render.TextInput;
import amg.style.render.Ui;
import amg.style.texture.PreviewCache;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

import java.nio.file.Path;
import java.util.List;

/** Gemeinsame Huelle: Panel, Kopfzeile, Suche, Eingabe-Weiterleitung. */
public abstract class AmgScreen extends Screen {
    private static final int[][] SIZES = {{820, 470}, {940, 560}, {1080, 640}};

    protected int px, py, pw, ph;
    protected final TextInput search = new TextInput();
    protected final Screen parent;
    protected float open = 0f;
    private float fps = 60f, menuMs = 1f;

    protected AmgScreen(String title, Screen parent) {
        super(Component.literal(title));
        this.parent = parent;
        search.max = 24;
    }

    public Screen parentScreen() {
        return parent;
    }

    protected abstract String chipLabel();

    protected abstract boolean isHub();

    protected abstract void body(GuiGraphicsExtractor g, int mx, int my);

    protected abstract boolean bodyClick(double mx, double my, int btn, boolean dbl);

    protected boolean bodyScroll(double mx, double my, double dy) {
        return false;
    }

    protected boolean bodyKey(int key) {
        return false;
    }

    protected boolean bodyTyped(int cp) {
        return false;
    }

    protected boolean bodyCapturing() {
        return false;
    }

    protected void bodyDrag(double mx, double my) {}

    protected void bodyRelease() {}

    protected void bodyDrop(List<Path> files) {}

    protected void onSearchChanged() {}

    protected void layout() {
        int[] s = SIZES[Math.max(0, Math.min(2, Settings.panelSize))];
        pw = Math.min(width - 16, s[0]);
        ph = Math.min(height - 28, s[1]);
        px = (width - pw) / 2;
        py = (height - ph) / 2;
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mx, int my, float delta) {
        long t0 = System.nanoTime();
        super.extractRenderState(g, mx, my, delta);
        Anim.tick();
        PreviewCache.newFrame();
        open = Anim.approach(open, 1f, 14f);
        Ui.alpha = Settings.animations ? Math.max(0.03f, Math.min(1f, open)) : 1f;
        layout();

        // Panel
        Ui.grad4(g, px, py, pw, ph, Ui.style(), 32, 20);
        Ui.rect(g, px, py, pw, ph, 0x44000000);
        Ui.border(g, px, py, pw, ph, 0xFF4A340C);
        Ui.rect(g, px + 3, py + ph, pw - 3, 3, 0x55000000);
        Ui.rect(g, px + pw, py + 3, 3, ph - 3, 0x55000000);

        header(g, mx, my);
        body(g, mx, my);
        Ui.alpha = 1f;

        float frame = Anim.dt;
        fps += ((1f / Math.max(0.0005f, frame)) - fps) * 0.05f;
        menuMs += (((System.nanoTime() - t0) / 1_000_000f) - menuMs) * 0.1f;
        if (Settings.fpsOverlay) {
            String s = Math.round(fps) + " FPS  ·  Menü " + (Math.round(menuMs * 10f) / 10f) + " ms";
            Ui.textR(g, font, s, px + pw, py + ph + 7, Ui.DIM);
        }
    }

    private void header(GuiGraphicsExtractor g, int mx, int my) {
        boolean hub = isHub();
        // Zurueck / Schliessen
        boolean hov = Ui.in(mx, my, px + 14, py + 10, 24, 24);
        Ui.rrect(g, px + 14, py + 10, 24, 24, 0xAA000000);
        Ui.border(g, px + 14, py + 10, 24, 24, hov ? Ui.GOLD_L : Ui.GOLD);
        Ui.textC(g, font, hub ? "X" : "<", px + 26, py + 18, Ui.GOLD_L);
        // Logo
        Icons.logo(g, px + 48, py + 14, 3, Ui.GOLD_L, 0xFF7A4A00);
        Ui.text(g, font, "Style", px + 48 + 60, py + 21, Ui.WHITE);
        // Chip
        int cx = px + 48 + 60 + font.width("Style") + 12;
        int cw = font.width(chipLabel()) + 16;
        Ui.rect(g, cx - 6, py + 12, 1, 20, 0xFF4A4A56);
        Ui.rrect(g, cx, py + 12, cw, 20, 0xCC000000);
        Ui.textC(g, font, chipLabel(), cx + cw / 2, py + 18, Ui.WHITE);
        // Rechts: Stil-Knopf und Suche
        int sw = Math.min(190, pw / 4);
        int sx = px + pw - 14 - sw;
        search.draw(g, font, sx, py + 11, sw, 22, "Suchen...");
        int bx = sx - 30;
        boolean dh = Ui.in(mx, my, bx, py + 11, 22, 22);
        Ui.rrect(g, bx, py + 11, 22, 22, 0xAA000000);
        Ui.border(g, bx, py + 11, 22, 22, dh ? Ui.GOLD_L : 0xFF5A5A66);
        Ui.rect(g, bx + 5, py + 16, 6, 12, Ui.GOLD);
        Ui.rect(g, bx + 11, py + 16, 6, 12, 0xFFF0F0F0);
        // Akzentlinie mit wanderndem Licht
        Ui.rect(g, px + 10, py + 46, pw - 20, 1, 0xFF6A4A10);
        int segW = pw / 3;
        float pos = (Anim.time * 0.22f) % 1.4f - 0.2f;
        int x0 = px + 10 + Math.round(pos * (pw - 20));
        for (int i = 0; i < 14; i++) {
            int a = x0 + segW * i / 14, b = x0 + segW * (i + 1) / 14;
            a = Math.max(a, px + 10);
            b = Math.min(b, px + pw - 10);
            if (b <= a) continue;
            float env = (float) Math.sin(Math.PI * (i + 0.5f) / 14f);
            Ui.rect(g, a, py + 46, b - a, 1, Ui.lerp(0xFF6A4A10, Ui.GOLD_L, env));
        }
    }

    protected void back() {
        Minecraft.getInstance().gui.setScreen(parent);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent e, boolean dbl) {
        double mx = e.x(), my = e.y();
        if (Ui.in(mx, my, px + 14, py + 10, 24, 24)) {
            back();
            return true;
        }
        int sw = Math.min(190, pw / 4);
        int bx = px + pw - 14 - sw - 30;
        if (Ui.in(mx, my, bx, py + 11, 22, 22)) {
            Settings.guiStyle = (Settings.guiStyle + 1) % 3;
            Settings.save();
            return true;
        }
        if (search.click(mx, my)) return true;
        if (bodyClick(mx, my, e.button(), dbl)) return true;
        return super.mouseClicked(e, dbl);
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent e) {
        bodyRelease();
        return super.mouseReleased(e);
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent e, double dx, double dy) {
        bodyDrag(e.x(), e.y());
        return super.mouseDragged(e, dx, dy);
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double sx, double sy) {
        if (bodyScroll(mx, my, sy)) return true;
        return super.mouseScrolled(mx, my, sx, sy);
    }

    @Override
    public boolean keyPressed(KeyEvent e) {
        int k = e.key();
        if (search.active) {
            String before = search.text;
            search.key(k);
            if (!before.equals(search.text)) onSearchChanged();
            return true;
        }
        if (bodyCapturing()) return bodyKey(k);
        if (bodyKey(k)) return true;
        if (k == 66) { // B schliesst
            Minecraft.getInstance().gui.setScreen(null);
            return true;
        }
        if (k == 256) { // Esc = zurueck
            back();
            return true;
        }
        return super.keyPressed(e);
    }

    @Override
    public boolean charTyped(CharacterEvent e) {
        int cp = e.codepoint();
        if (search.active) {
            search.typed(cp);
            onSearchChanged();
            return true;
        }
        if (bodyCapturing()) return bodyTyped(cp);
        return super.charTyped(e);
    }

    @Override
    public void onFilesDrop(List<Path> paths) {
        bodyDrop(paths);
    }

    @Override
    public void onClose() {
        back();
    }
}
