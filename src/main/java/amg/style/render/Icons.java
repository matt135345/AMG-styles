package amg.style.render;

import net.minecraft.client.gui.GuiGraphicsExtractor;

/** Kleine selbst gezeichnete Pixel-Icons (8x8). Kein Textur-Laden noetig, daher sehr guenstig. */
public final class Icons {
    public enum Bitmap {
        SWORD("......bb", ".....bab", "....bab.", "...bab..", "d.bab...", ".dab....", "..dd....", ".d..d..."),
        CRYSTAL("...cc...", "..cbbc..", ".cbbabc.", "cbbaaabc", "cbbaaabc", ".cbaabc.", "..cbbc..", "...cc..."),
        TOTEM(".cccccc.", ".cabbac.", ".caaaac.", ".cccccc.", "..cddc..", ".cddddc.", "..cddc..", "..cddc.."),
        PEARL("..cccc..", ".caaaac.", "caabbaac", "caabaaac", "caaaaaac", "caaaaaac", ".caaaac.", "..cccc.."),
        BOTTLE("...cc...", "...bb...", "..cbbc..", "..caac..", ".caaaac.", ".caaaac.", ".caaaac.", "..cccc.."),
        CHEST(".ccc.ccc", "caaaaaac", "caabbaac", ".caaaac.", ".caaaac.", ".caaaac.", ".caaaac.", "..cccc.."),
        HEART(".cc..cc.", "cabccbac", "caaaaaac", "caaaaaac", ".caaaac.", "..caac..", "...cc...", "........"),
        BLOCK("bbbbbbbb", "baaaaaac", "baaaaaac", "baaddaac", "baaddaac", "baaaaaac", "baaaaaac", "cccccccc"),
        STAR("...bb...", "...bb...", "bbbaabbb", ".baaaab.", "..baab..", ".baaaab.", ".bb..bb.", "b......b"),
        GEAR("..c..c..", ".caccac.", "c.aaaa.c", ".aa..aa.", ".aa..aa.", "c.aaaa.c", ".caccac.", "..c..c.."),
        BOX("cccccccc", "c......c", "c.aaaa.c", "c.a..a.c", "c.a..a.c", "c.aaaa.c", "c......c", "cccccccc"),
        FIRE("...a....", "..aab...", "..aab.a.", ".aabbaa.", ".aabbaab", ".aabbbab", "..aabba.", "...aaa.."),
        DROP("...aa...", "..aaaa..", ".aabbaa.", ".aabbaa.", "aaaabaaa", "aaaaaaaa", ".aaaaaa.", "..aaaa..");

        final String[] rows;

        Bitmap(String... rows) {
            this.rows = rows;
        }
    }

    public static final int[] GOLD = {0xFFE8A317, 0xFFFFD34D, 0xFF7A4E08, 0xFFFFF0A0};
    public static final int[] PURPLE = {0xFFB45CE6, 0xFFE2A6FF, 0xFF5A2380, 0xFFFF7AC8};
    public static final int[] PINK = {0xFFE86AA0, 0xFFFFB3D1, 0xFF8A2A52, 0xFFFFFFFF};
    public static final int[] CYAN = {0xFF3CC8C8, 0xFF9AF5F0, 0xFF1A6F78, 0xFFFFFFFF};
    public static final int[] RED = {0xFFD93A3A, 0xFFFF8A80, 0xFF7A1414, 0xFFFFD0D0};
    public static final int[] GREEN = {0xFF4CC26A, 0xFFA8F0B4, 0xFF1F6A34, 0xFFFFFFFF};
    public static final int[] BLUE = {0xFF4A7BE0, 0xFF9CC0FF, 0xFF1E3E88, 0xFFFFFFFF};
    public static final int[] GRAY = {0xFF9AA0AA, 0xFFE0E4EA, 0xFF4A4F58, 0xFFFFFFFF};
    public static final int[] ORANGE = {0xFFEE8A2C, 0xFFFFC27A, 0xFF8A4A10, 0xFFFFE6B0};
    public static final int[] BROWN = {0xFF9A6A3A, 0xFFD0A070, 0xFF55361A, 0xFFFFC040};
    public static final int[] DARK = {0xFF40404C, 0xFF7A7A90, 0xFF1A1A22, 0xFFB060FF};
    public static final int[] WHITE = {0xFFE8E8E8, 0xFFFFFFFF, 0xFF9A9AA0, 0xFFFFD34D};

    private Icons() {}

    /** Zeichnet das Icon in Laufstreifen (wenige fill-Aufrufe). */
    public static void draw(GuiGraphicsExtractor g, Bitmap b, int[] pal, int x, int y, int scale) {
        for (int r = 0; r < 8; r++) {
            String row = b.rows[r];
            int c = 0;
            while (c < 8) {
                char ch = row.charAt(c);
                if (ch == '.') {
                    c++;
                    continue;
                }
                int e = c;
                while (e + 1 < 8 && row.charAt(e + 1) == ch) e++;
                Ui.rect(g, x + c * scale, y + r * scale, (e - c + 1) * scale, scale, pal[ch - 'a']);
                c = e + 1;
            }
        }
    }

    /** Pixel-Logo "AMG" (5x5-Buchstaben). */
    public static void logo(GuiGraphicsExtractor g, int x, int y, int s, int color, int shadow) {
        String[] A = {".###.", "#...#", "#####", "#...#", "#...#"};
        String[] M = {"#...#", "##.##", "#.#.#", "#...#", "#...#"};
        String[] G = {".####", "#....", "#.###", "#...#", ".###."};
        String[][] letters = {A, M, G};
        for (int pass = 0; pass < 2; pass++) {
            int ox = pass == 0 ? s / 2 + 1 : 0, oy = pass == 0 ? s / 2 + 1 : 0;
            int col = pass == 0 ? shadow : color;
            for (int li = 0; li < 3; li++) {
                for (int r = 0; r < 5; r++) {
                    for (int c = 0; c < 5; c++) {
                        if (letters[li][r].charAt(c) == '#') {
                            Ui.rect(g, x + ox + li * 6 * s + c * s, y + oy + r * s, s, s, col);
                        }
                    }
                }
            }
        }
    }
}
