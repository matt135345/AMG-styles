package amg.style.gui;

import amg.style.config.Settings;
import amg.style.gui.page.*;
import amg.style.pack.PackManager;
import amg.style.render.Icons;
import amg.style.render.Icons.Bitmap;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.BooleanSupplier;
import java.util.function.Supplier;

/** Alle Gruppen, Seiten und Style-Kategorien an einer Stelle. */
public final class Registry {
    public enum Group {
        COMBAT("COMBAT", Bitmap.SWORD, Icons.GRAY),
        VISUALS("VISUALS", Bitmap.CRYSTAL, Icons.PURPLE),
        HUD("HUD", Bitmap.BOX, Icons.RED),
        COSMETICS("COSMETICS", Bitmap.CHEST, Icons.GOLD),
        UTILITY("UTILITY", Bitmap.BLOCK, Icons.GREEN),
        SETTINGS("SETTINGS", Bitmap.GEAR, Icons.ORANGE);

        public final String label;
        public final Bitmap icon;
        public final int[] pal;

        Group(String label, Bitmap icon, int[] pal) {
            this.label = label;
            this.icon = icon;
            this.pal = pal;
        }

        public String[] tabs() {
            return this == COSMETICS ? new String[]{"ITEMS", "EXTRAS"} : new String[]{""};
        }
    }

    public record PageDef(String id, String title, Bitmap icon, int[] pal, Supplier<Page> make,
                          BooleanSupplier active, Group group, int tab, String catId) {}

    private static final Map<String, Cat> CATS = new LinkedHashMap<>();
    private static final List<PageDef> ALL = new ArrayList<>();

    private static void cat(Cat c) {
        CATS.put(c.id(), c);
    }

    static {
        cat(new Cat("items", "Item Styles", Bitmap.BLOCK, Icons.GOLD, "textures/item/diamond.png", "textures/item/stick.png"));
        cat(new Cat("crystals", "Crystals", Bitmap.CRYSTAL, Icons.PURPLE, "textures/entity/end_crystal/end_crystal.png", "textures/item/end_crystal.png"));
        cat(new Cat("swords", "Schwerter", Bitmap.SWORD, Icons.GRAY, "textures/item/netherite_sword.png", "textures/item/diamond_sword.png"));
        cat(new Cat("totems", "Totems", Bitmap.TOTEM, Icons.GOLD, "textures/item/totem_of_undying.png"));
        cat(new Cat("armor", "Rüstung", Bitmap.CHEST, Icons.GRAY, "textures/item/netherite_chestplate.png", "textures/item/diamond_chestplate.png"));
        cat(new Cat("pearls", "Pearls", Bitmap.PEARL, Icons.CYAN, "textures/item/ender_pearl.png"));
        cat(new Cat("gapples", "Gapples", Bitmap.PEARL, Icons.GOLD, "textures/item/golden_apple.png", "textures/item/enchanted_golden_apple.png"));
        cat(new Cat("potions", "Potions", Bitmap.BOTTLE, Icons.PINK, "textures/item/splash_potion.png", "textures/item/potion.png"));
        cat(new Cat("xp", "XP-Flaschen", Bitmap.BOTTLE, Icons.GREEN, "textures/item/experience_bottle.png"));
        cat(new Cat("obsidian", "Obsidian", Bitmap.BLOCK, Icons.DARK, "textures/block/obsidian.png"));
        cat(new Cat("anchors", "Anchors", Bitmap.BLOCK, Icons.PURPLE, "textures/block/respawn_anchor_top.png", "textures/block/respawn_anchor_side0.png"));
        cat(new Cat("glowstone", "Glowstone", Bitmap.BLOCK, Icons.GOLD, "textures/block/glowstone.png"));
        cat(new Cat("cobwebs", "Cobwebs", Bitmap.STAR, Icons.WHITE, "textures/block/cobweb.png"));
        cat(new Cat("axes", "Äxte", Bitmap.SWORD, Icons.BROWN, "textures/item/netherite_axe.png", "textures/item/diamond_axe.png"));
        cat(new Cat("pickaxes", "Spitzhacken", Bitmap.SWORD, Icons.BLUE, "textures/item/netherite_pickaxe.png", "textures/item/diamond_pickaxe.png"));
        cat(new Cat("maces", "Maces", Bitmap.SWORD, Icons.DARK, "textures/item/mace.png"));
        cat(new Cat("wind", "Wind Charges", Bitmap.PEARL, Icons.WHITE, "textures/item/wind_charge.png"));
        cat(new Cat("shields", "Schilde", Bitmap.CHEST, Icons.BLUE, "textures/entity/shield/shield_base_nopattern.png"));
        cat(new Cat("elytra", "Elytren", Bitmap.STAR, Icons.GRAY, "textures/entity/equipment/wings/elytra.png", "textures/entity/elytra.png", "textures/item/elytra.png"));
        cat(new Cat("glint", "Glint", Bitmap.STAR, Icons.PURPLE, "textures/misc/enchanted_glint_item.png", "textures/misc/enchanted_glint_entity.png"));
        cat(new Cat("fire", "Feuer", Bitmap.FIRE, Icons.ORANGE, "textures/block/fire_0.png", "textures/block/fire_1.png"));
        cat(new Cat("hearts", "Herzen", Bitmap.HEART, Icons.RED, "textures/gui/sprites/hud/heart/full.png"));
        cat(new Cat("hunger", "Hunger", Bitmap.BOTTLE, Icons.BROWN, "textures/gui/sprites/hud/food_full.png"));
        cat(new Cat("hotbar", "Hotbar", Bitmap.BOX, Icons.BROWN, "textures/gui/sprites/hud/hotbar.png"));
        cat(new Cat("crosshair", "Crosshair", Bitmap.BOX, Icons.WHITE, "textures/gui/sprites/hud/crosshair.png"));
        cat(new Cat("inventory", "Inventar", Bitmap.CHEST, Icons.BROWN, "textures/gui/container/inventory.png"));
        cat(new Cat("sky", "Himmel", Bitmap.STAR, Icons.BLUE, "textures/environment/sun.png", "textures/environment/moon_phases.png"));
        cat(new Cat("font", "Schrift", Bitmap.BOX, Icons.WHITE, "textures/font/ascii.png"));
        cat(new Cat("stone", "Stein", Bitmap.BLOCK, Icons.GRAY, "textures/block/stone.png"));
        cat(new Cat("cobble", "Bruchstein", Bitmap.BLOCK, Icons.GRAY, "textures/block/cobblestone.png"));
        cat(new Cat("grass", "Grasblöcke", Bitmap.BLOCK, Icons.GREEN, "textures/block/grass_block_side.png"));
        cat(new Cat("sounds", "Sounds", Bitmap.GEAR, Icons.ORANGE));

        // COMBAT
        styles(Group.COMBAT, 0, "swords", "Swords");
        styles(Group.COMBAT, 0, "crystals", "Crystals");
        styles(Group.COMBAT, 0, "totems", "Totems");
        styles(Group.COMBAT, 0, "pearls", "Pearls");
        styles(Group.COMBAT, 0, "potions", "Potions");
        styles(Group.COMBAT, 0, "armor", "Armor");
        // VISUALS
        hitColor(Group.VISUALS, 0);
        death(Group.VISUALS, 0, "Death Effects");
        hitboxes(Group.VISUALS, 0);
        styles(Group.VISUALS, 0, "glint", "Glint");
        styles(Group.VISUALS, 0, "fire", "Feuer");
        styles(Group.VISUALS, 0, "hearts", "Herzen");
        styles(Group.VISUALS, 0, "hunger", "Hunger");
        styles(Group.VISUALS, 0, "sky", "Sky");
        particles(Group.VISUALS, 0);
        // HUD
        add(Group.HUD, 0, "custom", "Custom HUD", Bitmap.GEAR, Icons.RED, Pages::customHud,
                () -> Settings.hudEnabled, null);
        for (int i = 0; i < Settings.HUD_IDS.length; i++) {
            final int idx = i;
            add(Group.HUD, 0, Settings.HUD_IDS[i], Settings.HUD_NAMES[i], Bitmap.BOX, Icons.RED,
                    () -> Pages.hudModule(idx), () -> Settings.hudOn[idx], null);
        }
        // COSMETICS / ITEMS
        styles(Group.COSMETICS, 0, "items", "Item Styles");
        styles(Group.COSMETICS, 0, "crystals", "Crystal Styles");
        styles(Group.COSMETICS, 0, "swords", "Sword Styles");
        styles(Group.COSMETICS, 0, "totems", "Totem Styles");
        styles(Group.COSMETICS, 0, "armor", "Armor Styles");
        styles(Group.COSMETICS, 0, "pearls", "Pearls");
        styles(Group.COSMETICS, 0, "gapples", "Gapples");
        styles(Group.COSMETICS, 0, "xp", "XP-Flaschen");
        styles(Group.COSMETICS, 0, "obsidian", "Obsidian");
        styles(Group.COSMETICS, 0, "anchors", "Anchors");
        styles(Group.COSMETICS, 0, "glowstone", "Glowstone");
        styles(Group.COSMETICS, 0, "cobwebs", "Cobwebs");
        styles(Group.COSMETICS, 0, "axes", "Äxte");
        styles(Group.COSMETICS, 0, "pickaxes", "Spitzhacken");
        styles(Group.COSMETICS, 0, "maces", "Maces");
        styles(Group.COSMETICS, 0, "wind", "Wind Charges");
        styles(Group.COSMETICS, 0, "shields", "Schilde");
        styles(Group.COSMETICS, 0, "elytra", "Elytren");
        // COSMETICS / EXTRAS
        hitColor(Group.COSMETICS, 1);
        death(Group.COSMETICS, 1, "Death-Effekte");
        hitboxes(Group.COSMETICS, 1);
        styles(Group.COSMETICS, 1, "glint", "Glint");
        styles(Group.COSMETICS, 1, "fire", "Feuer");
        styles(Group.COSMETICS, 1, "hearts", "Herzen");
        styles(Group.COSMETICS, 1, "hunger", "Hunger");
        styles(Group.COSMETICS, 1, "hotbar", "Hotbar");
        styles(Group.COSMETICS, 1, "crosshair", "Crosshair");
        styles(Group.COSMETICS, 1, "inventory", "Inventar");
        styles(Group.COSMETICS, 1, "sky", "Himmel");
        styles(Group.COSMETICS, 1, "font", "Schrift");
        styles(Group.COSMETICS, 1, "stone", "Stein");
        styles(Group.COSMETICS, 1, "cobble", "Bruchstein");
        styles(Group.COSMETICS, 1, "grass", "Grasblöcke");
        styles(Group.COSMETICS, 1, "sounds", "Sounds");
        // UTILITY
        add(Group.UTILITY, 0, "modules", "Einstellungen", Bitmap.GEAR, Icons.GREEN, Pages::modules, null, null);
        add(Group.UTILITY, 0, "search", "Suchfunktion", Bitmap.STAR, Icons.GREEN, SearchPage::new, null, null);
        add(Group.UTILITY, 0, "import", "Import Manager", Bitmap.BLOCK, Icons.GREEN, ImportManagerPage::new, null, null);
        // SETTINGS
        add(Group.SETTINGS, 0, "gui", "GUI-Einstellungen", Bitmap.GEAR, Icons.ORANGE, Pages::gui, null, null);
        add(Group.SETTINGS, 0, "anim", "Animationen", Bitmap.STAR, Icons.ORANGE, Pages::animations, null, null);
        add(Group.SETTINGS, 0, "perf", "Performance", Bitmap.BOX, Icons.ORANGE, Pages::performance, null, null);
        add(Group.SETTINGS, 0, "reset", "Reset-Funktion", Bitmap.DROP, Icons.ORANGE, Pages::reset, null, null);
    }

    private static void add(Group g, int tab, String key, String title, Bitmap icon, int[] pal,
                            Supplier<Page> make, BooleanSupplier active, String catId) {
        ALL.add(new PageDef(g.name().toLowerCase() + ":" + tab + ":" + key, title, icon, pal, make, active, g, tab, catId));
    }

    private static void styles(Group g, int tab, String catId, String title) {
        Cat c = CATS.get(catId);
        add(g, tab, catId, title, c.icon(), c.pal(), () -> new StylesPage(c, title),
                () -> PackManager.selected(catId) != null, catId);
    }

    private static void hitColor(Group g, int tab) {
        add(g, tab, "hitcolor", "Hit Color", Bitmap.DROP, Icons.RED, HitColorPage::new, () -> Settings.hitCustom, null);
    }

    private static void death(Group g, int tab, String title) {
        add(g, tab, "death", title, Bitmap.FIRE, Icons.ORANGE, () -> new EffectsPage(false),
                () -> !"none".equals(Settings.deathEffect), null);
    }

    private static void particles(Group g, int tab) {
        add(g, tab, "particles", "Particles", Bitmap.STAR, Icons.PINK, () -> new EffectsPage(true),
                () -> !"none".equals(Settings.hitParticle), null);
    }

    private static void hitboxes(Group g, int tab) {
        add(g, tab, "hitboxes", "Hitboxen", Bitmap.BOX, Icons.WHITE, InfoPage::hitboxes, null, null);
    }

    private Registry() {}

    public static List<PageDef> pages(Group g, int tab) {
        List<PageDef> out = new ArrayList<>();
        for (PageDef d : ALL) if (d.group() == g && d.tab() == tab) out.add(d);
        return out;
    }

    public static List<PageDef> all() {
        return ALL;
    }

    public static PageDef find(String id) {
        for (PageDef d : ALL) if (d.id().equals(id)) return d;
        return null;
    }

    public static Cat cat(String id) {
        return CATS.get(id);
    }

    public static Iterable<Cat> cats() {
        return CATS.values();
    }

    /** Beste Seite fuer eine Style-Kategorie (bevorzugt Cosmetics). */
    public static PageDef pageForCat(String catId) {
        PageDef best = null;
        for (PageDef d : ALL) {
            if (catId.equals(d.catId())) {
                if (d.group() == Group.COSMETICS) return d;
                if (best == null) best = d;
            }
        }
        return best;
    }

    public static int moduleCount(Group g) {
        int n = 0;
        for (PageDef d : ALL) if (d.group() == g) n++;
        return n;
    }

    public static int activeCount(Group g) {
        int n = 0;
        for (PageDef d : ALL) if (d.group() == g && d.active() != null && d.active().getAsBoolean()) n++;
        return n;
    }

    /** Anzahl schaltbarer Module (fuer "x / y aktiv"). */
    public static int totalModules() {
        return Settings.HUD_IDS.length + 3 + CATS.size();
    }

    public static int activeModules() {
        int n = 0;
        if (Settings.hudEnabled) for (boolean b : Settings.hudOn) if (b) n++;
        if (!"none".equals(Settings.deathEffect)) n++;
        if (!"none".equals(Settings.hitParticle)) n++;
        if (Settings.hitCustom) n++;
        return n + PackManager.selectedCount();
    }
}
