package amg.style.gui.page;

import amg.style.render.Anim;
import amg.style.render.Ui;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.IntConsumer;
import java.util.function.IntSupplier;

/** Seite aus Zeilen (Schalter, Auswahl, Regler, Knoepfe, Farben). Fuer Einstellungen und HUD. */
public class FormPage implements Page {
    public interface Drawer {
        void draw(GuiGraphicsExtractor g, Font f, int x, int y, int w, int mx, int my);
    }

    public abstract static class Row {
        int x, y, w;

        abstract int height();

        abstract void draw(GuiGraphicsExtractor g, Font f, int mx, int my);

        boolean click(double mx, double my, int btn) {
            return false;
        }

        void drag(double mx) {}

        boolean dragging() {
            return false;
        }

        void release() {}
    }

    protected final String title;
    protected final String subtitle;
    protected final List<Row> rows = new ArrayList<>();
    private int x, y, w, h;
    private float scroll, scrollT;
    private Row dragRow;

    public FormPage(String title, String subtitle) {
        this.title = title;
        this.subtitle = subtitle;
    }

    public FormPage add(Row r) {
        rows.add(r);
        return this;
    }

    // ---------- Zeilen-Fabriken ----------

    private abstract static class Labeled extends Row {
        final String label, desc;

        Labeled(String label, String desc) {
            this.label = label;
            this.desc = desc;
        }

        @Override
        int height() {
            return 36;
        }

        void drawLabel(GuiGraphicsExtractor g, Font f, int maxW, boolean hov) {
            Ui.rrect(g, x, y, w, 32, hov ? Ui.TILE_HOVER : Ui.TILE);
            Ui.text(g, f, Ui.fit(f, label, maxW), x + 10, y + 7, Ui.WHITE);
            if (desc != null && !desc.isEmpty()) Ui.text(g, f, Ui.fit(f, desc, maxW), x + 10, y + 19, Ui.DIM);
        }
    }

    public static Row toggle(String label, String desc, BooleanSupplier get, Consumer<Boolean> set) {
        return new Labeled(label, desc) {
            float knob = get.getAsBoolean() ? 1f : 0f;

            @Override
            void draw(GuiGraphicsExtractor g, Font f, int mx, int my) {
                drawLabel(g, f, w - 80, Ui.in(mx, my, x, y, w, 32));
                boolean on = get.getAsBoolean();
                knob = Anim.approach(knob, on ? 1f : 0f, 18f);
                int tx = x + w - 52, ty = y + 8;
                Ui.rrect(g, tx, ty, 40, 16, on ? 0xFF8A5A0A : 0xFF3A3A44);
                Ui.border(g, tx, ty, 40, 16, on ? Ui.GOLD : 0xFF666672);
                Ui.rect(g, tx + 3 + Math.round(knob * 22), ty + 3, 12, 10, on ? Ui.GOLD_L : 0xFFB0B0BA);
            }

            @Override
            boolean click(double mx, double my, int btn) {
                if (Ui.in(mx, my, x, y, w, 32)) {
                    set.accept(!get.getAsBoolean());
                    return true;
                }
                return false;
            }
        };
    }

    public static Row choice(String label, String desc, String[] opts, IntSupplier get, IntConsumer set) {
        return new Labeled(label, desc) {
            @Override
            void draw(GuiGraphicsExtractor g, Font f, int mx, int my) {
                drawLabel(g, f, w - 190, Ui.in(mx, my, x, y, w, 32));
                int cx = x + w - 170;
                Ui.button(g, f, "<", cx, y + 6, 20, 20, mx, my, false);
                Ui.rect(g, cx + 22, y + 6, 106, 20, 0x88000000);
                Ui.textC(g, f, opts[Math.max(0, Math.min(opts.length - 1, get.getAsInt()))], cx + 75, y + 12, Ui.GOLD_L);
                Ui.button(g, f, ">", cx + 130, y + 6, 20, 20, mx, my, false);
            }

            @Override
            boolean click(double mx, double my, int btn) {
                int cx = x + w - 170;
                if (Ui.in(mx, my, cx, y + 6, 20, 20)) {
                    set.accept((get.getAsInt() + opts.length - 1) % opts.length);
                    return true;
                }
                if (Ui.in(mx, my, cx + 130, y + 6, 20, 20) || Ui.in(mx, my, cx + 22, y + 6, 106, 20)) {
                    set.accept((get.getAsInt() + 1) % opts.length);
                    return true;
                }
                return false;
            }
        };
    }

    public static Row slider(String label, String desc, int min, int max, String suffix, IntSupplier get, IntConsumer set) {
        return new Labeled(label, desc) {
            boolean drag;

            int bx() {
                return x + w - 200;
            }

            @Override
            void draw(GuiGraphicsExtractor g, Font f, int mx, int my) {
                drawLabel(g, f, w - 230, Ui.in(mx, my, x, y, w, 32));
                int v = get.getAsInt();
                float t = (v - min) / (float) (max - min);
                Ui.rect(g, bx(), y + 15, 150, 3, 0xFF3A3A44);
                Ui.rect(g, bx(), y + 15, Math.round(150 * t), 3, Ui.GOLD);
                Ui.rect(g, bx() + Math.round(150 * t) - 2, y + 11, 5, 11, Ui.GOLD_L);
                Ui.textR(g, f, v + suffix, x + w - 10, y + 12, Ui.GRAY);
            }

            @Override
            boolean click(double mx, double my, int btn) {
                if (Ui.in(mx, my, bx() - 4, y + 6, 158, 20)) {
                    drag = true;
                    drag(mx);
                    return true;
                }
                return false;
            }

            @Override
            void drag(double mx) {
                float t = (float) Math.max(0, Math.min(1, (mx - bx()) / 150.0));
                set.accept(min + Math.round(t * (max - min)));
            }

            @Override
            boolean dragging() {
                return drag;
            }

            @Override
            void release() {
                drag = false;
            }
        };
    }

    public static Row button(String label, String desc, String btn, Runnable action) {
        return new Labeled(label, desc) {
            int bw = 130;

            @Override
            void draw(GuiGraphicsExtractor g, Font f, int mx, int my) {
                bw = Math.max(110, f.width(btn) + 20);
                drawLabel(g, f, w - bw - 30, Ui.in(mx, my, x, y, w, 32));
                Ui.button(g, f, btn, x + w - 10 - bw, y + 6, bw, 20, mx, my, true);
            }

            @Override
            boolean click(double mx, double my, int btn2) {
                if (Ui.in(mx, my, x + w - 10 - bw, y + 6, bw, 20)) {
                    action.run();
                    return true;
                }
                return false;
            }
        };
    }

    /** Knopf, der erst beim zweiten Klick wirklich ausfuehrt. */
    public static Row confirmButton(String label, String desc, String btn, Runnable action) {
        return new Labeled(label, desc) {
            boolean armed;
            long armedAt;

            @Override
            void draw(GuiGraphicsExtractor g, Font f, int mx, int my) {
                if (armed && System.currentTimeMillis() - armedAt > 4000) armed = false;
                drawLabel(g, f, w - 190, Ui.in(mx, my, x, y, w, 32));
                Ui.button(g, f, armed ? "Sicher? Nochmal klicken" : btn, x + w - 160, y + 6, 150, 20, mx, my, true);
            }

            @Override
            boolean click(double mx, double my, int btn2) {
                if (!Ui.in(mx, my, x + w - 160, y + 6, 150, 20)) return false;
                if (armed) {
                    armed = false;
                    action.run();
                } else {
                    armed = true;
                    armedAt = System.currentTimeMillis();
                }
                return true;
            }
        };
    }

    public static Row colors(String label, int[] cols, IntSupplier get, IntConsumer set) {
        return new Labeled(label, null) {
            @Override
            void draw(GuiGraphicsExtractor g, Font f, int mx, int my) {
                drawLabel(g, f, 120, false);
                int cx = x + w - 10 - cols.length * 22;
                for (int i = 0; i < cols.length; i++) {
                    boolean sel = get.getAsInt() == cols[i];
                    Ui.rect(g, cx + i * 22, y + 6, 18, 20, cols[i]);
                    Ui.border(g, cx + i * 22, y + 6, 18, 20, sel ? Ui.GOLD_L : 0xFF444450);
                }
            }

            @Override
            boolean click(double mx, double my, int btn) {
                int cx = x + w - 10 - cols.length * 22;
                for (int i = 0; i < cols.length; i++) {
                    if (Ui.in(mx, my, cx + i * 22, y + 6, 18, 20)) {
                        set.accept(cols[i]);
                        return true;
                    }
                }
                return false;
            }
        };
    }

    public static Row info(String text) {
        return new Row() {
            List<String> lines;

            @Override
            int height() {
                return lines == null ? 24 : lines.size() * 11 + 8;
            }

            @Override
            void draw(GuiGraphicsExtractor g, Font f, int mx, int my) {
                if (lines == null) lines = Ui.wrap(f, text, w - 8);
                for (int i = 0; i < lines.size(); i++) Ui.text(g, f, lines.get(i), x + 4, y + 2 + i * 11, Ui.GRAY);
            }
        };
    }

    public static Row custom(int height, Drawer d) {
        return new Row() {
            @Override
            int height() {
                return height;
            }

            @Override
            void draw(GuiGraphicsExtractor g, Font f, int mx, int my) {
                d.draw(g, f, x, y, w, mx, my);
            }
        };
    }

    // ---------- Page ----------

    @Override
    public void bounds(int x, int y, int w, int h) {
        this.x = x;
        this.y = y;
        this.w = w;
        this.h = h;
    }

    private int contentH() {
        int t = 0;
        for (Row r : rows) t += r.height() + 4;
        return t;
    }

    @Override
    public void render(GuiGraphicsExtractor g, Font f, int mx, int my) {
        Ui.text(g, f, title, x, y + 2, Ui.WHITE);
        if (subtitle != null) Ui.text(g, f, Ui.fit(f, subtitle, w - f.width(title) - 20), x + f.width(title) + 12, y + 2, Ui.DIM);
        int top = y + 20, vh = h - 20;
        int max = Math.max(0, contentH() - vh);
        scrollT = Math.max(0, Math.min(max, scrollT));
        scroll = Anim.approach(scroll, scrollT, 16f);
        g.enableScissor(x, top, x + w, top + vh);
        int cy = top - Math.round(scroll);
        boolean inside = Ui.in(mx, my, x, top, w, vh);
        for (Row r : rows) {
            r.x = x;
            r.w = w - (max > 0 ? 8 : 0);
            r.y = cy;
            int rh = r.height();
            if (cy + rh >= top && cy <= top + vh) r.draw(g, f, inside ? mx : -1000, inside ? my : -1000);
            cy += rh + 4;
        }
        g.disableScissor();
        if (max > 0) {
            int th = Math.max(16, vh * vh / contentH());
            Ui.rect(g, x + w - 3, top + (vh - th) * Math.round(scroll) / Math.max(1, max), 2, th, 0x88FFB800);
        }
    }

    @Override
    public boolean click(double mx, double my, int btn, boolean dbl) {
        if (!Ui.in(mx, my, x, y + 20, w, h - 20)) return false;
        for (Row r : rows) {
            if (Ui.in(mx, my, r.x, r.y, r.w, r.height()) && r.click(mx, my, btn)) {
                if (r.dragging()) dragRow = r;
                return true;
            }
        }
        return false;
    }

    @Override
    public void drag(double mx, double my) {
        if (dragRow != null) dragRow.drag(mx);
    }

    @Override
    public void release() {
        if (dragRow != null) dragRow.release();
        dragRow = null;
    }

    @Override
    public boolean scroll(double mx, double my, double dy) {
        if (!Ui.in(mx, my, x, y, w, h)) return false;
        scrollT -= dy * 30;
        return true;
    }
}
