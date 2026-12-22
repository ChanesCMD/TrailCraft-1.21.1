package io.github.ChanesCMD.trailcraft.init;

import io.github.ChanesCMD.trailcraft.TrailCraft;
import io.github.ChanesCMD.trailcraft.block.OilLiquidBlock;
import io.github.ChanesCMD.trailcraft.water.SeaWaterFluid;
import io.github.ChanesCMD.trailcraft.water.Water;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.common.NeoForgeMod;
import net.neoforged.neoforge.common.SoundActions;
import net.neoforged.neoforge.fluids.BaseFlowingFluid;
import net.neoforged.neoforge.fluids.FluidInteractionRegistry;
import net.neoforged.neoforge.fluids.FluidType;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

import java.util.ArrayList;
import java.util.List;

/**
 * Свои жидкости (смеситель Create их делает, трубы качают, вёдрами разливаются): креозот — для пропитанных палок
 * (наливатель), танин — для дубления шкур в бочке, нефть — озёра, морская вода — моря и берега (генерация —
 * water/SeaWaterEvents). Текстура — ванильная вода, перекрашенная в цвет жидкости (ClientEvents.clientExtensions),
 * у морской воды цвет ещё и светлее цвета воды биома. JSON, текстуры вёдер и переводы — scripts/gen_fluids.py.
 */
public final class ModFluids {
    public static final DeferredRegister<FluidType> FLUID_TYPES = DeferredRegister.create(NeoForgeRegistries.Keys.FLUID_TYPES, TrailCraft.MODID);
    public static final DeferredRegister<Fluid> FLUIDS = DeferredRegister.create(Registries.FLUID, TrailCraft.MODID);
    public static final List<Liquid> ALL = new ArrayList<>();

    public static final Liquid CREOSOTE = new Liquid("creosote", 0xFF2A1C10, 1100, 1500);
    public static final Liquid TANNIN = new Liquid("tannin", 0xFF7A4A22, 1000, 1000);
    public static final Liquid OIL = new Liquid("oil", 0xFF18120C, 1200, 3000, Kind.OIL);
    /** Цвет — 0x5E8CE8 цвета морской воды биомов, осветлённый на Water.SEA_WATER_LIGHTEN. */
    public static final Liquid SEA_WATER = new Liquid("sea_water", Water.seaWaterColor(0x5E8CE8), 1025, 1000, Kind.SEA_WATER);

    private ModFluids() {}

    public static void init() {}

    private enum Kind { NORMAL, OIL, SEA_WATER }

    /** Жидкость: тип, источник и течение, блок в мире и ведро. color — ARGB, им красится текстура воды. */
    public static final class Liquid {
        public final String id;
        public final int color;
        public final DeferredHolder<FluidType, FluidType> type;
        public final DeferredHolder<Fluid, BaseFlowingFluid> source;
        public final DeferredHolder<Fluid, BaseFlowingFluid> flowing;
        public final DeferredBlock<LiquidBlock> block;
        public final DeferredItem<BucketItem> bucket;
        private BaseFlowingFluid.Properties properties;

        Liquid(String id, int color, int density, int viscosity) {
            this(id, color, density, viscosity, Kind.NORMAL);
        }

        Liquid(String id, int color, int density, int viscosity, Kind kind) {
            this.id = id;
            this.color = color;
            type = FLUID_TYPES.register(id, () -> createType(id, density, viscosity, kind));
            source = FLUIDS.register(id, () -> kind == Kind.SEA_WATER
                    ? new SeaWaterFluid.Source(properties)
                    : new BaseFlowingFluid.Source(properties));
            flowing = FLUIDS.register("flowing_" + id, () -> kind == Kind.SEA_WATER
                    ? new SeaWaterFluid.Flowing(properties)
                    : new BaseFlowingFluid.Flowing(properties));
            block = ModBlocks.BLOCKS.register(id, () -> kind == Kind.OIL
                    ? new OilLiquidBlock(source.get(), BlockBehaviour.Properties.ofFullCopy(Blocks.WATER))
                    : new LiquidBlock(source.get(), BlockBehaviour.Properties.ofFullCopy(Blocks.WATER)));
            bucket = ModItems.ITEMS.register(id + "_bucket",
                    () -> new BucketItem(source.get(), new Item.Properties().craftRemainder(Items.BUCKET).stacksTo(1)));
            BaseFlowingFluid.Properties fluidProperties = new BaseFlowingFluid.Properties(type, source, flowing)
                    .block(block).bucket(bucket);
            if (kind == Kind.OIL) {
                // скорость и дальность растекания как у лавы в обычном мире
                fluidProperties.slopeFindDistance(2).levelDecreasePerBlock(2).tickRate(30);
            } else if (kind == Kind.SEA_WATER) {
                // как у ванильной воды
                fluidProperties.explosionResistance(100f);
            }
            properties = fluidProperties;
            ALL.add(this);
        }

        private static FluidType createType(String id, int density, int viscosity, Kind kind) {
            FluidType.Properties props = FluidType.Properties.create()
                    .descriptionId("fluid_type." + TrailCraft.MODID + "." + id).density(density).viscosity(viscosity)
                    .sound(SoundActions.BUCKET_FILL, SoundEvents.BUCKET_FILL)
                    .sound(SoundActions.BUCKET_EMPTY, SoundEvents.BUCKET_EMPTY);
            if (kind == Kind.OIL) {
                // густая нефть: медленное движение, не тонет/не создаёт источники
                props.motionScale(0.0035).canSwim(false).canDrown(false)
                        .canConvertToSource(false).supportsBoating(false).canExtinguish(false);
                return new FluidType(props);
            }
            if (kind == Kind.SEA_WATER) {
                props.fallDistanceModifier(0F).canExtinguish(true).canConvertToSource(true)
                        .supportsBoating(true).canHydrate(true)
                        .sound(SoundActions.FLUID_VAPORIZE, SoundEvents.FIRE_EXTINGUISH);
                return new FluidType(props) {
                    @Override
                    public boolean canConvertToSource(FluidState state, LevelReader reader, BlockPos pos) {
                        if (reader instanceof Level level) {
                            return level.getGameRules().getBoolean(GameRules.RULE_WATER_SOURCE_CONVERSION);
                        }
                        return super.canConvertToSource(state, reader, pos);
                    }

                    @Override
                    public boolean canDrownIn(LivingEntity entity) {
                        // как у воды: существа с CAN_BREATHE_UNDER_WATER (рыбы и т. п.) в морской воде не тонут
                        return !entity.canBreatheUnderwater();
                    }

                    @Override
                    public boolean canSwim(Entity entity) {
                        // как у воды: чувствительные к воде (эндермен, снеговик) в морской воде не плавают
                        return super.canSwim(entity)
                                && !(entity instanceof LivingEntity living && living.isSensitiveToWater());
                    }
                };
            }
            return new FluidType(props);
        }
    }

    /** Регистрирует взаимодействие лавы с морской водой (как с пресной: обсидиан/булыжник, потом серый гранит). */
    private static void registerInteractions() {
        FluidInteractionRegistry.addInteraction(NeoForgeMod.LAVA_TYPE.value(),
                new FluidInteractionRegistry.InteractionInformation(SEA_WATER.type.get(),
                        state -> state.isSource() ? Blocks.OBSIDIAN.defaultBlockState() : Blocks.COBBLESTONE.defaultBlockState()));
    }

    @EventBusSubscriber(modid = TrailCraft.MODID, bus = EventBusSubscriber.Bus.MOD)
    public static final class ModBus {
        @SubscribeEvent
        public static void onCommonSetup(FMLCommonSetupEvent event) {
            event.enqueueWork(ModFluids::registerInteractions);
        }
    }
}
