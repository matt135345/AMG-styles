package amg.style.event;

import amg.style.AmgStyle;
import amg.style.gui.HubScreen;
import amg.style.texture.PackApplier;
import amg.style.visual.HitColor;
import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.resources.Identifier;
import org.lwjgl.glfw.GLFW;

/** Taste B (aenderbar unter Steuerung), Start-Ereignisse. */
public final class EventHandler {
    public static KeyMapping open;

    private EventHandler() {}

    public static void register() {
        KeyMapping.Category category = KeyMapping.Category.register(Identifier.fromNamespaceAndPath(AmgStyle.ID, "main"));
        open = KeyMappingHelper.registerKeyMapping(
                new KeyMapping("key.amgstyle.open", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_B, category));

        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            while (open.consumeClick()) {
                if (mc.gui.screen() == null) mc.gui.setScreen(new HubScreen());
            }
        });

        ClientLifecycleEvents.CLIENT_STARTED.register(mc -> {
            PackApplier.ensureEnabledAtStartup();
            HitColor.apply();
        });
    }
}
