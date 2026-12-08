package io.github.ChanesCMD.trailcraft.food;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

/** Абсолютные игровые дни: базовые даты и накопленный бонус погреба. */
public record FoodAge(int createdDay, int freshUntil, int staleUntil, int cellarBonusDays) {
    public static final Codec<FoodAge> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.INT.fieldOf("created").forGetter(FoodAge::createdDay),
            Codec.INT.fieldOf("fresh").forGetter(FoodAge::freshUntil),
            Codec.INT.fieldOf("stale").forGetter(FoodAge::staleUntil),
            Codec.INT.optionalFieldOf("cellar_bonus", 0).forGetter(FoodAge::cellarBonusDays)
    ).apply(instance, FoodAge::new));

    public static final StreamCodec<ByteBuf, FoodAge> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, FoodAge::createdDay,
            ByteBufCodecs.VAR_INT, FoodAge::freshUntil,
            ByteBufCodecs.VAR_INT, FoodAge::staleUntil,
            ByteBufCodecs.VAR_INT, FoodAge::cellarBonusDays,
            FoodAge::new);

    public int effectiveFreshUntil() {
        return freshUntil + cellarBonusDays;
    }

    public int effectiveStaleUntil() {
        return staleUntil + cellarBonusDays;
    }

    public Stage stage(int day) {
        if (day < effectiveFreshUntil()) return Stage.FRESH;
        if (day < effectiveStaleUntil()) return Stage.STALE;
        return Stage.SPOILED;
    }

    public int daysLeft(int day) {
        return Math.max(0, effectiveFreshUntil() - day);
    }

    public FoodAge withBonus(int days) {
        return new FoodAge(createdDay, freshUntil, staleUntil, cellarBonusDays + days);
    }

    public enum Stage { FRESH, STALE, SPOILED }
}
