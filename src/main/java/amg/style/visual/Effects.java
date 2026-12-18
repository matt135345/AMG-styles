package amg.style.visual;

import amg.style.config.Settings;
import amg.style.render.Icons;
import amg.style.render.Icons.Bitmap;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientEntityEvents;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.client.Minecraft;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;

import java.util.Random;

/** Kosmetische Partikel bei Tod und Treffer. Rein clientseitig, ohne Mixins. */
public final class Effects {
    public static final String[] IDS = {"none", "flame", "soul", "heart", "endrod", "totem", "poof", "cloud", "firework"};
    public static final String[] NAMES = {"Aus", "Flammen", "Seelenflammen", "Herzen", "End-Stäbe", "Totem", "Rauchwolke", "Wolken", "Feuerwerk"};
    public static final Bitmap[] ICONS = {Bitmap.BOX, Bitmap.FIRE, Bitmap.FIRE, Bitmap.HEART, Bitmap.STAR, Bitmap.TOTEM, Bitmap.PEARL, Bitmap.PEARL, Bitmap.STAR};
    public static final int[][] PALS = {Icons.DARK, Icons.ORANGE, Icons.CYAN, Icons.RED, Icons.WHITE, Icons.GOLD, Icons.GRAY, Icons.WHITE, Icons.PINK};

    private static final Random RNG = new Random();

    private Effects() {}

    public static void register() {
        ClientEntityEvents.ENTITY_UNLOAD.register((entity, level) -> {
            if ("none".equals(Settings.deathEffect)) return;
            if (entity instanceof LivingEntity le && le.isDeadOrDying() && entity != Minecraft.getInstance().player) {
                burst(type(Settings.deathEffect), le.getX(), le.getY() + le.getBbHeight() / 2.0, le.getZ(), Settings.effectAmount);
            }
        });
        AttackEntityCallback.EVENT.register((player, level, hand, entity, hit) -> {
            if (level.isClientSide() && !"none".equals(Settings.hitParticle) && entity instanceof LivingEntity le) {
                burst(type(Settings.hitParticle), le.getX(), le.getY() + le.getBbHeight() * 0.6, le.getZ(), Math.max(3, Settings.effectAmount / 2));
            }
            return InteractionResult.PASS;
        });
    }

    public static ParticleOptions type(String id) {
        return switch (id) {
            case "flame" -> ParticleTypes.FLAME;
            case "soul" -> ParticleTypes.SOUL_FIRE_FLAME;
            case "heart" -> ParticleTypes.HEART;
            case "endrod" -> ParticleTypes.END_ROD;
            case "totem" -> ParticleTypes.TOTEM_OF_UNDYING;
            case "poof" -> ParticleTypes.POOF;
            case "cloud" -> ParticleTypes.CLOUD;
            case "firework" -> ParticleTypes.FIREWORK;
            default -> null;
        };
    }

    public static void burst(ParticleOptions p, double x, double y, double z, int n) {
        Minecraft mc = Minecraft.getInstance();
        if (p == null || mc.level == null) return;
        for (int i = 0; i < n; i++) {
            mc.level.addParticle(p, x + (RNG.nextDouble() - 0.5) * 0.6, y + (RNG.nextDouble() - 0.5) * 0.6,
                    z + (RNG.nextDouble() - 0.5) * 0.6, (RNG.nextDouble() - 0.5) * 0.15, RNG.nextDouble() * 0.15,
                    (RNG.nextDouble() - 0.5) * 0.15);
        }
    }

    /** Test-Knopf: Effekt kurz vor dem Spieler. */
    public static boolean test(String id) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null) return false;
        double yaw = Math.toRadians(mc.player.getYRot());
        double x = mc.player.getX() - Math.sin(yaw) * 2.0, z = mc.player.getZ() + Math.cos(yaw) * 2.0;
        burst(type(id), x, mc.player.getY() + 1.0, z, Settings.effectAmount);
        return true;
    }
}
