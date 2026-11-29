package io.github.ChanesCMD.trailcraft.health;

import com.mojang.serialization.Codec;

import java.util.ArrayList;
import java.util.List;

/** HP частей тела игрока (сохраняется в attachment). */
public final class BodyHealthData {
    public final float[] hp;

    public BodyHealthData() {
        this.hp = BodyHealth.MAX.clone();
    }

    public BodyHealthData(float[] values) {
        this.hp = BodyHealth.normalize(values);
    }

    public static final Codec<BodyHealthData> CODEC = Codec.FLOAT.listOf().xmap(
            list -> new BodyHealthData(fromList(list)),
            data -> toList(data.hp));

    private static float[] fromList(List<Float> list) {
        float[] out = new float[BodyHealth.MAX.length];
        for (int i = 0; i < out.length && i < list.size(); i++) {
            out[i] = list.get(i);
        }
        return out;
    }

    private static List<Float> toList(float[] hp) {
        List<Float> list = new ArrayList<>(hp.length);
        for (float v : hp) {
            list.add(v);
        }
        return list;
    }
}
