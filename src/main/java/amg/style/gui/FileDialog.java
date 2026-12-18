package amg.style.gui;

import amg.style.AmgStyle;
import org.lwjgl.PointerBuffer;
import org.lwjgl.system.MemoryStack;

import java.lang.reflect.Method;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * Nativer Datei-Dialog ueber LWJGL-TinyFD (liegt Minecraft bei). Der Aufruf geschieht per Reflection:
 * ist die Klasse nicht vorhanden, faellt die Mod auf Drag &amp; Drop zurueck, statt abzustuerzen.
 */
public final class FileDialog {
    private FileDialog() {}

    /** @return gewaehlte Dateien (leer bei Abbruch) oder null, wenn kein Dialog verfuegbar ist. */
    public static List<Path> pickZips() {
        try (MemoryStack stack = MemoryStack.stackPush()) {
            PointerBuffer filters = stack.mallocPointer(2);
            filters.put(stack.UTF8("*.zip"));
            filters.put(stack.UTF8("*.ZIP"));
            filters.flip();
            Class<?> tfd = Class.forName("org.lwjgl.util.tinyfd.TinyFileDialogs");
            Method m = tfd.getMethod("tinyfd_openFileDialog", CharSequence.class, CharSequence.class,
                    PointerBuffer.class, CharSequence.class, boolean.class);
            Object r = m.invoke(null, "AMG Style - Texturepack(s) waehlen", "", filters, "Texturepacks (*.zip)", true);
            List<Path> out = new ArrayList<>();
            if (r instanceof String s && !s.isEmpty()) {
                for (String part : s.split("\\|")) if (!part.isBlank()) out.add(Path.of(part));
            }
            return out;
        } catch (Throwable t) {
            AmgStyle.LOG.warn("Datei-Dialog nicht verfuegbar: {}", t.toString());
            return null;
        }
    }
}
