package io.github.ChanesCMD.trailcraft.health;

import io.github.ChanesCMD.trailcraft.init.ModAttachments;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;

/**
 * Здоровье по частям тела для модульного HP в HUD. Части живут отдельно от ванильного здоровья:
 * падение сначала съедает ноги (случайную), потом тело, тепловой урон — незащищённые части.
 */
public final class BodyHealth {
    public enum Part { HEAD, TORSO, LEFT_ARM, RIGHT_ARM, LEFT_LEG, RIGHT_LEG }

    /** Состояние части тела; цвета — в HUD. */
    public enum State { INTACT, DAMAGED, CRITICAL, DESTROYED, PROSTHESIS }

    /** Доля здоровья, ниже которой часть считается повреждённой и критической. */
    public static final float DAMAGED_BELOW = 0.66f, CRITICAL_BELOW = 0.33f;

    /** Максимум HP каждой части в порядке {@link Part}. */
    public static final float[] MAX = {5f, 10f, 5f, 5f, 5f, 5f};

    /** Через сколько тиков после уничтожения часть можно начинать лечить (90 с). */
    public static final int DESTROY_COOLDOWN = 90 * 20;

    public static State state(Player player, Part part) {
        float fraction = fraction(player, part);
        if (fraction <= 0) {
            return State.DESTROYED;
        }
        if (fraction < CRITICAL_BELOW) {
            return State.CRITICAL;
        }
        return fraction < DAMAGED_BELOW ? State.DAMAGED : State.INTACT;
    }

    /** Доля HP части (0..1): на клиенте — из последней посылки, на сервере — из attachment. */
    public static float fraction(Player player, Part part) {
        float[] hp = player.level().isClientSide
                ? ClientBodyHealth.hp()
                : data(player).hp;
        return Math.max(0f, Math.min(1f, hp[part.ordinal()] / MAX[part.ordinal()]));
    }

    /** Оставшаяся доля КД (1 — только уничтожена, 0 — уже можно лечить). */
    public static float cooldown(Player player, Part part) {
        int[] cooldown = player.level().isClientSide
                ? ClientBodyHealth.cooldown()
                : data(player).cooldown;
        return Math.max(0f, Math.min(1f, cooldown[part.ordinal()] / (float) DESTROY_COOLDOWN));
    }

    public static boolean isDestroyed(Player player, Part part) {
        return fraction(player, part) <= 0f;
    }

    public static BodyHealthData data(Player player) {
        return player.getData(ModAttachments.BODY_HEALTH);
    }

    /** Все части целы (тогда фигурку в HUD не рисуем). */
    public static boolean isFull(Player player) {
        for (Part part : Part.values()) {
            if (fraction(player, part) < 1f) {
                return false;
            }
        }
        return true;
    }

    public static void reset(ServerPlayer player) {
        player.setData(ModAttachments.BODY_HEALTH, new BodyHealthData());
    }

    /** Ванильное здоровье = доля суммы HP частей; пока хоть одна часть жива, игрок не умирает. */
    public static void applyHealth(ServerPlayer player) {
        BodyHealthData data = data(player);
        float sum = 0f;
        float total = 0f;
        for (int i = 0; i < MAX.length; i++) {
            sum += data.hp[i];
            total += MAX[i];
        }
        float health = total <= 0f ? 0f : player.getMaxHealth() * sum / total;
        player.setHealth(Math.max(0f, Math.min(player.getMaxHealth(), health)));
    }

    public static float[] normalize(float[] values) {
        float[] out = new float[MAX.length];
        for (int i = 0; i < out.length; i++) {
            out[i] = i < values.length ? Math.max(0f, Math.min(MAX[i], values[i])) : MAX[i];
        }
        return out;
    }

    private BodyHealth() {}
}
