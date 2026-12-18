package amg.style.mixin;

import amg.style.visual.HitColor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Greift in die OverlayTexture (Treffer-Overlay) ein. Das Ziel wird per Namen angegeben, damit der Code
 * ohne Minecraft-Typen kompiliert. Passt eine Stelle nicht, wird sie einfach uebersprungen
 * (defaultRequire = 0, required = false) und Hit Color bleibt auf Vanilla.
 */
@Mixin(targets = "net.minecraft.client.renderer.texture.OverlayTexture")
public abstract class OverlayTextureMixin {

    // 0xB20000FF: Rot mit Alpha 178 im ABGR-Format
    @ModifyConstant(method = "<init>", constant = @Constant(intValue = -1308622593), require = 0)
    private int amg$hurtAbgr(int original) {
        return HitColor.initAbgr(original);
    }

    // 0xB2FF0000: Rot mit Alpha 178 im ARGB-Format
    @ModifyConstant(method = "<init>", constant = @Constant(intValue = -1291911168), require = 0)
    private int amg$hurtArgb(int original) {
        return HitColor.initArgb(original);
    }

    @Inject(method = "<init>", at = @At("RETURN"), require = 0)
    private void amg$capture(CallbackInfo ci) {
        HitColor.capture(this);
    }
}
