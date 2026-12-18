package amg.style;

import amg.style.config.Settings;
import amg.style.event.EventHandler;
import amg.style.hud.HudManager;
import amg.style.pack.PackManager;
import amg.style.texture.PackApplier;
import amg.style.visual.Effects;
import net.fabricmc.api.ClientModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Einstiegspunkt der AMG-Style-Mod (nur Client). */
public class AmgStyle implements ClientModInitializer {
    public static final String ID = "amgstyle";
    public static final Logger LOG = LoggerFactory.getLogger(ID);

    @Override
    public void onInitializeClient() {
        PackManager.init();
        Settings.init(PackManager.dir());
        // Dateien des aktiven Packs ggf. neu erzeugen, bevor Minecraft die Pack-Liste das erste Mal liest.
        PackApplier.rebuildIfNeeded();
        EventHandler.register();
        HudManager.register();
        Effects.register();
        LOG.info("AMG Style geladen. Taste B oeffnet das Menue.");
    }
}
