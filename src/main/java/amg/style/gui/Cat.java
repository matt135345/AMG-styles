package amg.style.gui;

import amg.style.render.Icons;

/** Eine Style-Kategorie (ein Pack-Ordner) mit Icon und Pfaden fuer das Vorschaubild. */
public record Cat(String id, String name, Icons.Bitmap icon, int[] pal, String... previews) {}
