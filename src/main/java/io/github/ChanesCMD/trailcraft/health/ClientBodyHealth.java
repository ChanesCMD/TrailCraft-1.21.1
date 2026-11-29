package io.github.ChanesCMD.trailcraft.health;

/** Последние HP частей тела, которые сервер прислал клиенту (для HUD). */
public final class ClientBodyHealth {
    private static float[] hp = BodyHealth.MAX.clone();

    public static float[] get() {
        return hp;
    }

    public static void set(float[] values) {
        hp = BodyHealth.normalize(values);
    }

    private ClientBodyHealth() {}
}
