package io.github.ChanesCMD.trailcraft.water;

import io.github.ChanesCMD.trailcraft.TrailCraft;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.FluidTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;

/**
 * Вода (жажда) работает как голод: тратится со временем, быстрее при беге (прыжки воду не тратят); на нуле — урон, как от голода.
 * Пьют ПКМ пустой рукой по воде или из фляги на поясе. Все числа черновые. TODO: уточнить.
 */
public final class Water {
    /** Полный запас: 10 капель по 2 единицы, как у еды. */
    public static final int MAX = 20;
    /**
     * Жажда за тик просто так и дополнительно за тик бега; каждая накопленная единица жажды отнимает единицу воды.
     * Вода тратится вдвое медленнее, чем в первой версии.
     */
    public static final float THIRST_PER_TICK = 1f / 2400, SPRINT_THIRST_PER_TICK = 1f / 600;
    /** Сколько воды даёт один глоток (из воды и из фляги) и сколько тиков между глотками. */
    public static final int DRINK_AMOUNT = 4, DRINK_COOLDOWN = 10;
    /**
     * Морская вода (жидкость trailcraft:sea_water в биомах #trailcraft:salt_water — море и его берега) утоляет
     * жажду как пресная, но накладывает «Солёную жажду» (ModEffects.SALT_THIRST) на SALT_DURATION тиков: за тик и
     * уровень эффекта — SALT_THIRST_PER_TICK жажды.
     */
    public static final int SALT_DURATION = 600;
    public static final float SALT_THIRST_PER_TICK = 1f / 400;
    /** Биомы, где вода — морская (water/SeaWaterEvents превращает её в trailcraft:sea_water). */
    public static final TagKey<Biome> SALT_WATER = TagKey.create(Registries.BIOME,
            ResourceLocation.fromNamespaceAndPath(TrailCraft.MODID, "salt_water"));
    /** Тэг жидкости морской воды (trailcraft:sea_water и её течение): по нему определяем солёность. */
    public static final TagKey<Fluid> SEA_WATER_FLUID = TagKey.create(Registries.FLUID,
            ResourceLocation.fromNamespaceAndPath(TrailCraft.MODID, "sea_water"));
    /** На сколько морская вода светлее цвета воды биома (доля белого, 0..1). */
    public static final float SEA_WATER_LIGHTEN = 0.16f;
    /**
     * Ширина смешивания цвета воды на границе биомов, блоков. Ваниль смешивает воду в радиусе настройки
     * biomeBlendRadius (обычно 2, то есть 5×5 блоков); для воды берём не меньше этого значения, чтобы море и
     * река переходили друг в друга плавно, а не ступенькой по границе биома.
     */
    public static final int WATER_BLEND_RADIUS = 8;
    /** Выше этого запаса воды бег тратит вдвое меньше выносливости (Stamina.SPRINT_COST_WATERED). */
    public static final int WELL_WATERED = MAX * 7 / 10;
    /** Фляга на поясе: сколько в ней глотков (каждый — DRINK_AMOUNT воды). */
    public static final int FLASK_SIPS = 10;
    /** На нуле: урон 1 раз в столько тиков (как от голода). */
    public static final int DAMAGE_INTERVAL = 80;

    /**
     * Вода в этом месте морская. Решает жидкость (trailcraft:sea_water), а не биом. Гидралла и ванильные водяные
     * растения хранят ванильную воду, поэтому в морском биоме считаем их морскими; длинная водоросль уже содержит
     * sea_water сама.
     */
    public static boolean isSalty(Level level, BlockPos pos) {
        FluidState state = level.getFluidState(pos);
        if (state.is(SEA_WATER_FLUID)) {
            return true;
        }
        return state.is(FluidTags.WATER) && !(level.getBlockState(pos).getBlock() instanceof LiquidBlock)
                && level.getBiome(pos).is(SALT_WATER);
    }

    /** Осветлить цвет воды (RGB) для морской воды: чуть светлее цвета воды биома. */
    public static int seaWaterColor(int rgb) {
        // Возвращает цвет с непрозрачной альфой; для смешивания в WaterColorMixin берётся только RGB.
        int r = rgb >> 16 & 0xFF, g = rgb >> 8 & 0xFF, b = rgb & 0xFF;
        r = Math.round(r + (255 - r) * SEA_WATER_LIGHTEN);
        g = Math.round(g + (255 - g) * SEA_WATER_LIGHTEN);
        b = Math.round(b + (255 - b) * SEA_WATER_LIGHTEN);
        return 0xFF000000 | r << 16 | g << 8 | b;
    }

    public static final ResourceKey<DamageType> THIRST_DAMAGE =
            ResourceKey.create(Registries.DAMAGE_TYPE, ResourceLocation.fromNamespaceAndPath(TrailCraft.MODID, "thirst"));

    /** Состояние на сервере, которое не сохраняется. */
    public static class Tracker {
        public float thirst;
        public int damageTimer;
        public int drinkCooldown;
        /** Урон от жажды отложен на следующий тик: глоток успевает примениться (иначе «выпил и умер»). */
        public boolean pendingDamage;
        public int lastSent = -1;
    }

    /** Сервер → клиент: текущий запас воды. */
    public record SyncPayload(int value) implements CustomPacketPayload {
        public static final Type<SyncPayload> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(TrailCraft.MODID, "water"));
        public static final StreamCodec<ByteBuf, SyncPayload> STREAM_CODEC =
                StreamCodec.composite(ByteBufCodecs.VAR_INT, SyncPayload::value, SyncPayload::new);

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }
    }

    /** Клиент → сервер: игрок хочет попить из воды перед собой. Сервер проверяет сам. */
    public record DrinkPayload() implements CustomPacketPayload {
        public static final DrinkPayload INSTANCE = new DrinkPayload();
        public static final Type<DrinkPayload> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(TrailCraft.MODID, "drink"));
        public static final StreamCodec<ByteBuf, DrinkPayload> STREAM_CODEC = StreamCodec.unit(INSTANCE);

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }
    }

    /** Клиент → сервер: вылить воду из фляги на поясе (кнопка «Вылить»). */
    public record FlaskPourPayload() implements CustomPacketPayload {
        public static final FlaskPourPayload INSTANCE = new FlaskPourPayload();
        public static final Type<FlaskPourPayload> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(TrailCraft.MODID, "flask_pour"));
        public static final StreamCodec<ByteBuf, FlaskPourPayload> STREAM_CODEC = StreamCodec.unit(INSTANCE);

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }
    }

    /** Клиент → сервер: глоток из фляги на поясе (кнопка «Выпить»). */
    public record FlaskDrinkPayload() implements CustomPacketPayload {
        public static final FlaskDrinkPayload INSTANCE = new FlaskDrinkPayload();
        public static final Type<FlaskDrinkPayload> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(TrailCraft.MODID, "flask_drink"));
        public static final StreamCodec<ByteBuf, FlaskDrinkPayload> STREAM_CODEC = StreamCodec.unit(INSTANCE);

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }
    }

    private Water() {}
}
