package io.github.ChanesCMD.trailcraft.animal;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

/** Счётчик сброшенных перьев и время последнего сброса (dayTime). */
public record FeatherState(int dropped, long lastDrop) {
    public static final FeatherState EMPTY = new FeatherState(0, -1L);
    public static final Codec<FeatherState> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.INT.optionalFieldOf("dropped", 0).forGetter(FeatherState::dropped),
            Codec.LONG.optionalFieldOf("last_drop", -1L).forGetter(FeatherState::lastDrop)
    ).apply(instance, FeatherState::new));

    public FeatherState afterDrop(long now) {
        return new FeatherState(dropped + 1, now);
    }
}
