package io.github.ChanesCMD.trailcraft.health;

import io.github.ChanesCMD.trailcraft.init.ModAttachments;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;

/**
 * Здоровье по частям тела. Тело — это ванильные 20 HP; голова (10) и конечности (8) живут отдельно.
 * Потеря головы быстро убивает тело, потеря конечности медленно отнимает HP тела.
 */
public final class BodyHealth {
    public enum Part { HEAD, TORSO, LEFT_ARM, RIGHT_ARM, LEFT_LEG, RIGHT_LEG }

    /** Состояние части тела; цвета — в HUD. */
    public enum State { INTACT, DAMAGED, CRITICAL, DESTROYED, PROSTHESIS }

    /** Доля здоровья, ниже которой часть считается повреждённой и критической. */
    public static final float DAMAGED_BELOW = 0.66f, CRITICAL_BELOW = 0.33f;

    /** Максимум HP каждой части: голова 10, тело 20 (ванильное), руки/ноги по 8. */
    public static final float[] MAX = {10f, 20f, 8f, 8f, 8f, 8f};

    /** Через сколько тиков после уничтожения часть можно начинать лечить (90 с). */
    public static final int DESTROY_COOLDOWN = 90 * 20;

    /** Шанс успешного прыжка: одна сломанная нога и две сломанные ноги. */
    public static final float JUMP_CHANCE_ONE_LEG = 0.5f, JUMP_CHANCE_BOTH_LEGS = 0.25f;

    /** Вертикальная скорость неудачного прыжка: подскок примерно на 0,25 блока. */
    public static final double FAILED_JUMP_POWER = 0.165;

    /** Раз в сколько тиков кровь отнимает 2 HP тела (2 с). */
    public static final int BLEED_PERIOD = 40;

    /** Сколько тиков после окончания бинта кровь не отнимает HP (1 с). */
    public static final int BLEED_RESUME_DELAY = 20;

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

    /** Доля HP части: тело — ванильное здоровье, остальные — из attachment/посылки. */
    public static float fraction(Player player, Part part) {
        if (part == Part.TORSO) {
            float max = player.getMaxHealth();
            return max <= 0 ? 0f : Math.max(0f, Math.min(1f, player.getHealth() / max));
        }
        float[] hp = player.level().isClientSide
                ? ClientBodyHealth.hp()
                : data(player).hp;
        return Math.max(0f, Math.min(1f, hp[part.ordinal()] / MAX[part.ordinal()]));
    }

    /** Оставшаяся доля КД (1 — только уничтожена, 0 — уже можно лечить). */
    public static float cooldown(Player player, Part part) {
        if (part == Part.TORSO) {
            return 0f;
        }
        int[] cooldown = player.level().isClientSide
                ? ClientBodyHealth.cooldown()
                : data(player).cooldown;
        return Math.max(0f, Math.min(1f, cooldown[part.ordinal()] / (float) DESTROY_COOLDOWN));
    }

    public static boolean isDestroyed(Player player, Part part) {
        return fraction(player, part) <= 0f;
    }

    /** Наложен ли на конечность бинт (кровотечение временно остановлено). */
    public static boolean bandaged(Player player, Part part) {
        // Лечение снимает бинт: у целой конечности его на худе быть не должно,
        // даже если пауза кровотечения ещё не дотикала.
        if (part == Part.TORSO || !isDestroyed(player, part)) {
            return false;
        }
        int[] pause = player.level().isClientSide
                ? ClientBodyHealth.bleedPause()
                : data(player).bleedPause;
        return pause[part.ordinal()] > 0;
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

    public static float[] normalize(float[] values) {
        float[] out = new float[MAX.length];
        for (int i = 0; i < out.length; i++) {
            out[i] = i < values.length ? Math.max(0f, Math.min(MAX[i], values[i])) : MAX[i];
        }
        return out;
    }

    private BodyHealth() {}
}
