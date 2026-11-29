package io.github.ChanesCMD.trailcraft.health;

/** Последние HP частей тела и КД, которые сервер прислал клиенту (для HUD). */
public final class ClientBodyHealth {
    private static float[] hp = BodyHealth.MAX.clone();
    private static int[] cooldown = new int[BodyHealth.MAX.length];

    public static float[] hp() {
        return hp;
    }

    public static int[] cooldown() {
        return cooldown;
    }

    public static void set(float[] values, int[] cooldowns) {
        hp = BodyHealth.normalize(values);
        cooldown = new int[BodyHealth.MAX.length];
        for (int i = 0; i < cooldown.length; i++) {
            cooldown[i] = i < cooldowns.length ? cooldowns[i] : 0;
        }
    }

    private ClientBodyHealth() {}
}
