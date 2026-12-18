package amg.style.pack;

/** Ein importiertes Texturepack (Datei liegt in config/amgstyle/packs/&lt;kategorie&gt;/). */
public record PackInfo(String category, String file, String name, boolean enabled, boolean favorite, long size) {
    public String key() {
        return category + "/" + file;
    }
}
