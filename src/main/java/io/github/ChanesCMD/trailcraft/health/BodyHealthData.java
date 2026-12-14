package io.github.ChanesCMD.trailcraft.health;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.world.damagesource.DamageSource;

import java.util.ArrayList;
import java.util.List;

/** HP частей тела игрока и КД восстановления после уничтожения (сохраняется в attachment). */
public final class BodyHealthData {
    public final float[] hp;
    /** Оставшиеся тики КД после уничтожения части; 0 — можно лечить. */
    public final int[] cooldown;
    /** Оставшиеся тики, на которые бинт остановил кровотечение конечности (не сохраняется). */
    public final int[] bleedPause = new int[BodyHealth.MAX.length];
    /** Тики до следующего урона от кровотечения; в паузе бинта не идёт (не сохраняется). */
    public int bleedTimer;
    /** Сколько HP тело потеряло именно от кровотечения за эту жизнь (не сохраняется). */
    public float bleedDamage;
    /** Последний урон не от кровотечения — им и подписывается смерть, если кровь отняла меньше 3 HP. */
    public DamageSource lastCause;

    public BodyHealthData() {
        this.hp = BodyHealth.MAX.clone();
        this.cooldown = new int[BodyHealth.MAX.length];
        this.bleedTimer = BodyHealth.BLEED_PERIOD;
    }

    public BodyHealthData(float[] hp, int[] cooldown) {
        this.hp = BodyHealth.normalize(hp);
        this.cooldown = new int[BodyHealth.MAX.length];
        for (int i = 0; i < this.cooldown.length; i++) {
            this.cooldown[i] = i < cooldown.length ? Math.max(0, Math.min(BodyHealth.DESTROY_COOLDOWN, cooldown[i])) : 0;
        }
        this.bleedTimer = BodyHealth.BLEED_PERIOD;
    }

    public static final Codec<BodyHealthData> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.FLOAT.listOf().fieldOf("hp").forGetter(data -> toFloats(data.hp)),
            Codec.INT.listOf().fieldOf("cooldown").forGetter(data -> toInts(data.cooldown))
    ).apply(instance, (hp, cooldown) -> new BodyHealthData(fromFloats(hp), fromInts(cooldown))));

    private static float[] fromFloats(List<Float> list) {
        float[] out = new float[BodyHealth.MAX.length];
        for (int i = 0; i < out.length && i < list.size(); i++) {
            out[i] = list.get(i);
        }
        return out;
    }

    private static int[] fromInts(List<Integer> list) {
        int[] out = new int[BodyHealth.MAX.length];
        for (int i = 0; i < out.length && i < list.size(); i++) {
            out[i] = list.get(i);
        }
        return out;
    }

    private static List<Float> toFloats(float[] hp) {
        List<Float> list = new ArrayList<>(hp.length);
        for (float v : hp) {
            list.add(v);
        }
        return list;
    }

    private static List<Integer> toInts(int[] values) {
        List<Integer> list = new ArrayList<>(values.length);
        for (int v : values) {
            list.add(v);
        }
        return list;
    }
}
