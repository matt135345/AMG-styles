package amg.style.render;

import amg.style.config.Settings;

/** Zeitbasierte, billige Animationen (keine Objekte pro Frame). */
public final class Anim {
    private static long last = System.nanoTime();
    public static float dt = 0.016f;
    public static float time = 0f;

    private Anim() {}

    /** Einmal pro Frame aufrufen. */
    public static void tick() {
        long n = System.nanoTime();
        dt = Math.min(0.1f, Math.max(0.0005f, (n - last) / 1_000_000_000f));
        last = n;
        time += dt;
    }

    public static float speed() {
        return Settings.animSpeed == 0 ? 0.6f : Settings.animSpeed == 2 ? 1.7f : 1f;
    }

    /** Weiche Annaeherung an den Zielwert. Ohne Animationen springt der Wert sofort. */
    public static float approach(float cur, float target, float rate) {
        if (!Settings.animations) return target;
        float k = 1f - (float) Math.exp(-rate * speed() * dt);
        return cur + (target - cur) * k;
    }
}
