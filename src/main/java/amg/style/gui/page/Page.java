package amg.style.gui.page;

import amg.style.gui.AmgScreen;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;

import java.nio.file.Path;
import java.util.List;

/** Eine Seite im Inhaltsbereich eines Moduls. */
public interface Page {
    /** Wird jeden Frame vor render() aufgerufen (Layout). */
    void bounds(int x, int y, int w, int h);

    void render(GuiGraphicsExtractor g, Font f, int mx, int my);

    boolean click(double mx, double my, int btn, boolean dbl);

    default void attach(AmgScreen screen) {}

    default boolean scroll(double mx, double my, double dy) {
        return false;
    }

    default void drag(double mx, double my) {}

    default void release() {}

    /** Taste gedrueckt. true = verbraucht. */
    default boolean key(int key) {
        return false;
    }

    default boolean typed(int codepoint) {
        return false;
    }

    /** true, solange die Seite selbst ein Textfeld bearbeitet (dann gehen alle Tasten an die Seite). */
    default boolean capturesInput() {
        return false;
    }

    default void filter(String query) {}

    default void drop(List<Path> files) {}

    default void onShow() {}
}
