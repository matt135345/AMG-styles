package amg.style.hud;

import amg.style.AmgStyle;
import amg.style.config.Settings;
import amg.style.render.Ui;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;

/**
 * FPS-, CPS-, Koordinaten- und Armor-HUD. Texte werden nur alle ~150 ms neu gebaut und gecacht,
 * pro Frame wird nur gezeichnet (keine neuen Objekte im Render-Tick).
 */
public final class HudManager {
    private static final String[][] LINES = {{"FPS: 0"}, {"CPS: 0 | 0"}, {"XYZ: -", ""}, {"", "", "", ""}};
    private static final int[][] COLORS = new int[4][4];
    private static final int[] WIDTHS = new int[4];
    private static final String[][] PREVIEW = {
            {"FPS: 144"},
            {"CPS: 8 | 5"},
            {"XYZ: 120.5 / 64.0 / -230.2", "Blick: Nord"},
            {"Helm 87%", "Brust 64%", "Hose 91%", "Schuhe 45%"}};
    private static final String[] SLOT_NAMES = {"Helm", "Brust", "Hose", "Schuhe"};
    private static final EquipmentSlot[] SLOTS = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
    private static final String[] DIRS = {"Süd", "West", "Nord", "Ost"};

    private static long lastRefresh, fpsT = System.currentTimeMillis();
    private static int frames;
    private static float fps;
    private static final long[] LEFT = new long[64], RIGHT = new long[64];
    private static int li, ri;
    private static boolean prevL, prevR;

    private HudManager() {}

    public static void register() {
        HudElementRegistry.attachElementBefore(VanillaHudElements.CHAT,
                Identifier.fromNamespaceAndPath(AmgStyle.ID, "hud"), HudManager::render);
    }

    private static void render(GuiGraphicsExtractor g, DeltaTracker delta) {
        Minecraft mc = Minecraft.getInstance();
        if (!Settings.hudEnabled || mc.player == null) return;
        frames++;
        if (Settings.hudOn[1]) pollClicks(mc);
        refresh(mc);
        Font f = mc.font;
        int sw = mc.getWindow().getGuiScaledWidth(), sh = mc.getWindow().getGuiScaledHeight();
        for (int i = 0; i < 4; i++) {
            if (!Settings.hudOn[i]) continue;
            String[] lines = LINES[i];
            int w = WIDTHS[i], h = lines.length * 10 + 4;
            int x = Math.max(0, Math.min(sw - w, Settings.hudX[i]));
            int y = Math.max(0, Math.min(sh - h, Settings.hudY[i]));
            box(g, f, lines, i == 3 ? COLORS[3] : null, x, y, w);
        }
    }

    private static void pollClicks(Minecraft mc) {
        long now = System.currentTimeMillis();
        boolean l = mc.options.keyAttack.isDown(), r = mc.options.keyUse.isDown();
        if (l && !prevL) LEFT[li++ & 63] = now;
        if (r && !prevR) RIGHT[ri++ & 63] = now;
        prevL = l;
        prevR = r;
    }

    private static int count(long[] buf, long now) {
        int n = 0;
        for (long t : buf) if (t > now - 1000) n++;
        return n;
    }

    private static void refresh(Minecraft mc) {
        long now = System.currentTimeMillis();
        if (now - lastRefresh < 150) return;
        lastRefresh = now;
        Font f = mc.font;
        if (Settings.hudOn[0]) {
            if (now - fpsT >= 500) {
                fps = frames * 1000f / (now - fpsT);
                frames = 0;
                fpsT = now;
            }
            LINES[0][0] = "FPS: " + Math.round(fps);
        }
        if (Settings.hudOn[1]) LINES[1][0] = "CPS: " + count(LEFT, now) + " | " + count(RIGHT, now);
        if (Settings.hudOn[2] && mc.player != null) {
            LINES[2][0] = String.format("XYZ: %.1f / %.1f / %.1f", mc.player.getX(), mc.player.getY(), mc.player.getZ());
            float yaw = ((mc.player.getYRot() % 360f) + 360f) % 360f;
            LINES[2][1] = "Blick: " + DIRS[((int) ((yaw + 45f) / 90f)) % 4];
        }
        if (Settings.hudOn[3] && mc.player != null) {
            for (int s = 0; s < 4; s++) {
                ItemStack st = mc.player.getItemBySlot(SLOTS[s]);
                if (st.isEmpty()) {
                    LINES[3][s] = SLOT_NAMES[s] + " -";
                    COLORS[3][s] = 0xFF777777;
                } else if (st.getMaxDamage() > 0) {
                    int pct = Math.max(0, 100 - st.getDamageValue() * 100 / st.getMaxDamage());
                    LINES[3][s] = SLOT_NAMES[s] + " " + pct + "%";
                    COLORS[3][s] = Ui.lerp(0xFFFF5555, 0xFF55FF55, pct / 100f);
                } else {
                    LINES[3][s] = SLOT_NAMES[s] + " ok";
                    COLORS[3][s] = 0xFF55FF55;
                }
            }
        }
        for (int i = 0; i < 4; i++) {
            int w = 0;
            for (String l : LINES[i]) w = Math.max(w, f.width(l));
            WIDTHS[i] = w + 8;
        }
    }

    private static void box(GuiGraphicsExtractor g, Font f, String[] lines, int[] cols, int x, int y, int w) {
        int h = lines.length * 10 + 4;
        if (Settings.hudBackground) g.fill(x, y, x + w, y + h, 0x80000000);
        for (int i = 0; i < lines.length; i++) {
            g.text(f, lines[i], x + 4, y + 3 + i * 10, cols != null ? cols[i] : Settings.hudColor, Settings.hudShadow);
        }
    }

    // ---------- Vorschau fuer das GUI und den Editor ----------

    public static int previewWidth(Font f, int id) {
        int w = 0;
        for (String l : PREVIEW[id]) w = Math.max(w, f.width(l));
        return w + 8;
    }

    public static int previewHeight(int id) {
        return PREVIEW[id].length * 10 + 4;
    }

    public static void drawPreview(GuiGraphicsExtractor g, Font f, int id, int x, int y) {
        box(g, f, PREVIEW[id], null, x, y, previewWidth(f, id));
    }

    public static void drawPreviewModule(GuiGraphicsExtractor g, Font f, int id, int x, int y) {
        drawPreview(g, f, id, x, y);
    }

    public static void drawPreviewBlock(GuiGraphicsExtractor g, Font f, int x, int y) {
        int cx = x;
        boolean any = false;
        for (int i = 0; i < 4; i++) {
            if (!Settings.hudOn[i]) continue;
            any = true;
            drawPreview(g, f, i, cx, y);
            cx += previewWidth(f, i) + 8;
        }
        if (!any) g.text(f, "Kein HUD-Modul eingeschaltet", x, y + 8, 0xFF8A8A96, true);
    }
}
