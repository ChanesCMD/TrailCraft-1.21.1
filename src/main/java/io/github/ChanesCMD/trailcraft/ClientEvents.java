package io.github.ChanesCMD.trailcraft;

import io.github.ChanesCMD.trailcraft.init.ModBlocks;
import io.github.ChanesCMD.trailcraft.init.ModFluids;
import io.github.ChanesCMD.trailcraft.init.ModItems;
import net.minecraft.client.model.HumanoidArmorModel;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.renderer.BiomeColors;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.material.FluidState;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;
import io.github.ChanesCMD.trailcraft.client.BackpackLayer;
import io.github.ChanesCMD.trailcraft.client.ClothingLayer;
import io.github.ChanesCMD.trailcraft.client.ThrownSpearRenderer;
import io.github.ChanesCMD.trailcraft.client.CushionRenderer;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.client.resources.PlayerSkin;
import io.github.ChanesCMD.trailcraft.client.TrailCampfireRenderer;
import io.github.ChanesCMD.trailcraft.init.ModBlockEntities;
import io.github.ChanesCMD.trailcraft.client.animal.CapercaillieModel;
import io.github.ChanesCMD.trailcraft.client.animal.CapercaillieRenderer;
import io.github.ChanesCMD.trailcraft.client.animal.TrailAnimalModel;
import io.github.ChanesCMD.trailcraft.client.animal.TrailAnimalRenderer;
import io.github.ChanesCMD.trailcraft.client.animal.VanillaLook;
import io.github.ChanesCMD.trailcraft.animal.Species;
import io.github.ChanesCMD.trailcraft.init.ModAnimals;
import io.github.ChanesCMD.trailcraft.init.ModEntities;

@EventBusSubscriber(modid = TrailCraft.MODID, bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class ClientEvents {

    /** true = цвет травы берётся из биома (grass_color в JSON биома); false = один фиксированный цвет GRASS_COLOR везде. */
    private static final boolean USE_BIOME_TINT = true;

    /** Запасной цвет (для предметов в руке и при USE_BIOME_TINT = false): ванильная трава равнин #91BD59. */
    private static final int GRASS_COLOR = 0x91BD59;

    @SubscribeEvent
    public static void entityRenderers(EntityRenderersEvent.RegisterRenderers e) {
        e.registerEntityRenderer(ModEntities.THROWN_SPEAR.get(), ThrownSpearRenderer::new);
        e.registerEntityRenderer(ModEntities.PEBBLE.get(), net.minecraft.client.renderer.entity.ThrownItemRenderer::new);
        e.registerEntityRenderer(ModEntities.CAPERCAILLIE.get(), CapercaillieRenderer::new);
        e.registerEntityRenderer(ModEntities.CUSHION.get(), CushionRenderer::new);
        e.registerBlockEntityRenderer(ModBlockEntities.CAMPFIRE.get(), TrailCampfireRenderer::new);
        e.registerBlockEntityRenderer(ModBlockEntities.LOG_PILE.get(), io.github.ChanesCMD.trailcraft.client.LogPileRenderer::new);
        e.registerBlockEntityRenderer(io.github.ChanesCMD.trailcraft.init.ModSmelting.STONE_ANVIL_ENTITY.get(),
                io.github.ChanesCMD.trailcraft.client.StoneAnvilRenderer::new);
        e.registerBlockEntityRenderer(ModBlockEntities.WOOD_CHEST.get(), io.github.ChanesCMD.trailcraft.client.WoodChestRenderer::new);
        e.registerBlockEntityRenderer(ModBlockEntities.CELLAR_SHELF.get(), io.github.ChanesCMD.trailcraft.client.CellarShelfRenderer::new);
        // укреплённый бак — свой тип блок-сущности, рисуется рендером бака Create (жидкость внутри)
        e.registerBlockEntityRenderer(io.github.ChanesCMD.trailcraft.init.ModReinforced.TANK_ENTITY.get(),
                com.simibubi.create.content.fluids.tank.FluidTankRenderer::new);
        for (Species species : Species.values()) {
            if (VanillaLook.has(species)) {
                VanillaLook.register(e, species);  // корова, свинья и др. — ванильные модели
            } else {
                e.registerEntityRenderer(ModAnimals.type(species), context -> new TrailAnimalRenderer<>(context, species));
            }
        }
    }

    /** Сундуки своих пород в руке и в инвентаре рисуются моделью сундука (client/WoodChestItemRenderer). */
    @SubscribeEvent
    public static void clientExtensions(net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent e) {
        io.github.ChanesCMD.trailcraft.client.WoodChestItemRenderer.register(e);
        // креозот и танин — ванильная вода в цвете жидкости; у морской воды свои, более прозрачные текстуры
        for (io.github.ChanesCMD.trailcraft.init.ModFluids.Liquid liquid : io.github.ChanesCMD.trailcraft.init.ModFluids.ALL) {
            e.registerFluidType(new net.neoforged.neoforge.client.extensions.common.IClientFluidTypeExtensions() {
                @Override
                public net.minecraft.resources.ResourceLocation getStillTexture() {
                    return stillTexture(liquid);
                }

                @Override
                public net.minecraft.resources.ResourceLocation getFlowingTexture() {
                    return flowingTexture(liquid);
                }

                @Override
                public int getTintColor() {
                    return liquid.color;
                }

                @Override
                public int getTintColor(FluidState state, BlockAndTintGetter getter, BlockPos pos) {
                    if (liquid == ModFluids.SEA_WATER) {
                        // Цвет воды биома; осветление морской воды и плавное смешивание делает WaterColorMixin.
                        // Ванильная вода идёт через тот же BiomeColors, поэтому получается общий градиент.
                        return BiomeColors.getAverageWaterColor(getter, pos) | 0xFF000000;
                    }
                    return liquid.color;
                }
            }, liquid.type.get());
        }
    }

    /**
     * Морская вода использует свои текстуры (scripts/gen_water.py): альфа 140 вместо 230,
     * иначе море выглядело полностью непрозрачным. Пресная вода и креозот с танином — ванильная текстура.
     */
    private static net.minecraft.resources.ResourceLocation stillTexture(io.github.ChanesCMD.trailcraft.init.ModFluids.Liquid liquid) {
        return seaWater(liquid)
                ? net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(TrailCraft.MODID, "block/sea_water_still")
                : net.minecraft.resources.ResourceLocation.withDefaultNamespace("block/water_still");
    }

    private static net.minecraft.resources.ResourceLocation flowingTexture(io.github.ChanesCMD.trailcraft.init.ModFluids.Liquid liquid) {
        return seaWater(liquid)
                ? net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(TrailCraft.MODID, "block/sea_water_flow")
                : net.minecraft.resources.ResourceLocation.withDefaultNamespace("block/water_flow");
    }

    private static boolean seaWater(io.github.ChanesCMD.trailcraft.init.ModFluids.Liquid liquid) {
        return liquid == io.github.ChanesCMD.trailcraft.init.ModFluids.SEA_WATER;
    }

    /** Рюкзак на спине — у обоих видов скина игрока. */
    @SubscribeEvent
    public static void playerLayers(EntityRenderersEvent.AddLayers e) {
        for (PlayerSkin.Model skin : e.getSkins()) {
            if (e.getSkin(skin) instanceof PlayerRenderer renderer) {
                renderer.addLayer(new BackpackLayer(renderer));
                renderer.addLayer(new ClothingLayer(renderer, e.getEntityModels()));
            }
        }
    }

    @SubscribeEvent
    public static void entityLayers(EntityRenderersEvent.RegisterLayerDefinitions e) {
        e.registerLayerDefinition(ClothingLayer.LAYER,
                () -> net.minecraft.client.model.geom.builders.LayerDefinition.create(
                        HumanoidArmorModel.createBodyLayer(new CubeDeformation(0.5f)), 64, 32));
        e.registerLayerDefinition(CapercaillieModel.LAYER, CapercaillieModel::createBodyLayer);
        for (Species species : Species.values()) {
            if (!VanillaLook.has(species)) {
                e.registerLayerDefinition(TrailAnimalRenderer.layer(species), () -> TrailAnimalModel.createLayer(TrailAnimalModel.load(species.id)));
            }
        }
    }

    /** Укреплённая труба рисуется, как труба Create: ободки, стыки и сливы добавляет PipeAttachmentModel. */
    @SubscribeEvent
    public static void wrapPipeModels(net.neoforged.neoforge.client.event.ModelEvent.ModifyBakingResult e) {
        // укреплённые трубы (и помпа, умная труба, вентиль): ободки, стыки, сливы и корпус Create дорисовывает
        // своими моделями (PipeAttachmentModel, как у его труб) — в нашей гамме
        io.github.ChanesCMD.trailcraft.client.model.ReinforcedSprites.clearCache();
        // листва по сезонам (client/SeasonColors): осенью и зимой — свои текстуры; у хвои их нет, она не меняется
        io.github.ChanesCMD.trailcraft.client.SeasonColors.clearCache();
        // Земля в обрешётке: почва — обычная модель, рамка — квады по ModelData (без BER).
        io.github.ChanesCMD.trailcraft.client.model.FramedSoilModel.clearCache();
        for (var state : ModBlocks.CELLAR_EARTH.get().getStateDefinition().getPossibleStates()) {
            e.getModels().computeIfPresent(net.minecraft.client.renderer.block.BlockModelShaper.stateToModelLocation(state),
                    (location, model) -> new io.github.ChanesCMD.trailcraft.client.model.FramedSoilModel(model));
        }
        for (net.minecraft.world.level.block.Block block : net.minecraft.core.registries.BuiltInRegistries.BLOCK) {
            boolean ours = TrailCraft.MODID.equals(net.minecraft.core.registries.BuiltInRegistries.BLOCK.getKey(block).getNamespace());
            // листва азалии ванильная, но зимой у неё своя текстура — её модели тоже оборачиваем
            boolean azalea = block == net.minecraft.world.level.block.Blocks.AZALEA_LEAVES
                    || block == net.minecraft.world.level.block.Blocks.FLOWERING_AZALEA_LEAVES;
            if (block instanceof net.minecraft.world.level.block.LeavesBlock && (ours || azalea)) {
                for (var state : block.getStateDefinition().getPossibleStates()) {
                    e.getModels().computeIfPresent(net.minecraft.client.renderer.block.BlockModelShaper.stateToModelLocation(state),
                            (location, model) -> new io.github.ChanesCMD.trailcraft.client.SeasonColors.LeavesModel(model));
                }
            }
        }
        for (net.minecraft.world.level.block.Block pipe : java.util.List.<net.minecraft.world.level.block.Block>of(
                ModBlocks.REINFORCED_FLUID_PIPE.get(), ModBlocks.REINFORCED_GLASS_FLUID_PIPE.get(),
                ModBlocks.REINFORCED_ENCASED_FLUID_PIPE.get(), io.github.ChanesCMD.trailcraft.init.ModReinforced.PUMP.get(),
                io.github.ChanesCMD.trailcraft.init.ModReinforced.SMART_PIPE.get(),
                io.github.ChanesCMD.trailcraft.init.ModReinforced.VALVE.get())) {
            for (var state : pipe.getStateDefinition().getPossibleStates()) {
                e.getModels().computeIfPresent(net.minecraft.client.renderer.block.BlockModelShaper.stateToModelLocation(state),
                        (location, model) -> new io.github.ChanesCMD.trailcraft.client.model.ReinforcedSprites.Model(
                                com.simibubi.create.content.fluids.PipeAttachmentModel.withAO(model)));
            }
        }
        // паровой двигатель и свисток на укреплённом баке — в его гамме (client/model/ReinforcedAttachmentModel)
        for (net.minecraft.world.level.block.Block block : java.util.List.<net.minecraft.world.level.block.Block>of(
                com.simibubi.create.AllBlocks.STEAM_ENGINE.get(), com.simibubi.create.AllBlocks.STEAM_WHISTLE.get())) {
            for (var state : block.getStateDefinition().getPossibleStates()) {
                e.getModels().computeIfPresent(net.minecraft.client.renderer.block.BlockModelShaper.stateToModelLocation(state),
                        (location, model) -> new io.github.ChanesCMD.trailcraft.client.model.ReinforcedAttachmentModel(model));
            }
        }
    }

    @SubscribeEvent
    public static void blockColors(RegisterColorHandlersEvent.Block e) {
        e.register((state, level, pos, tint) ->
                        io.github.ChanesCMD.trailcraft.client.SeasonColors.grass(
                                USE_BIOME_TINT && level != null && pos != null
                                        ? BiomeColors.getAverageGrassColor(level, pos)
                                        : GRASS_COLOR, level, pos, state),
                // дёрн
                ModBlocks.BUROZEM_GRASS.get(),
                ModBlocks.CHERNOZEM_GRASS.get(),
                ModBlocks.ZHELTOZEM_GRASS.get(),
                ModBlocks.PEAT_GRASS.get(),
                ModBlocks.LOAM_GRASS.get(),
                ModBlocks.CLAY_BLUE_GRASS.get(),
                ModBlocks.CLAY_GRAY_GRASS.get(),
                ModBlocks.CLAY_WHITE_GRASS.get(),
                ModBlocks.CLAY_RED_GRASS.get(),
                // трава-растения
                ModBlocks.GRASS_SMALL.get(),
                ModBlocks.GRASS_MEDIUM.get(),
                ModBlocks.GRASS_TALL.get(),
                ModBlocks.HIGH_DENSE_GRASS.get(),
                ModBlocks.DENSE_GRASS.get(),
                // дикие травы, водосбор, рогоз и кусты — листва/стебли тинтуются цветом травы биома,
                // цветы и ягоды лежат в overlay без тинта
                ModBlocks.MILLET.get(),
                ModBlocks.NETTLE.get(),
                ModBlocks.PLANTAIN.get(),
                ModBlocks.WORMWOOD.get(),
                ModBlocks.QUACKGRASS.get(),
                ModBlocks.ANNUAL_BLUEGRASS.get(),
                ModBlocks.COLTSFOOT.get(),
                ModBlocks.RAGWEED.get(),
                ModBlocks.MUGWORT.get(),
                ModBlocks.AMARANTH.get(),
                ModBlocks.HORSEWEED.get(),
                ModBlocks.SANDBUR.get(),
                ModBlocks.PUNCTUREVINE.get(),
                ModBlocks.YARROW.get(),
                ModBlocks.COLUMBINE.get(),
                ModBlocks.CATTAIL.get(),
                ModBlocks.WILD_CARROT.get(),
                ModBlocks.WILD_POTATO.get(),
                ModBlocks.WILD_JUTE.get(),
                ModBlocks.CURRANT_BUSH.get(),
                ModBlocks.CLOUDBERRY_BUSH.get(),
                ModBlocks.GOOSEBERRY_BUSH.get(),
                ModBlocks.BLACKBERRY_BUSH.get());
    }

    @SubscribeEvent
    public static void itemColors(RegisterColorHandlersEvent.Item e) {
        e.register((stack, tint) -> GRASS_COLOR,
                ModItems.BUROZEM_GRASS.get(),
                ModItems.CHERNOZEM_GRASS.get(),
                ModItems.ZHELTOZEM_GRASS.get(),
                ModItems.PEAT_GRASS.get(),
                ModItems.LOAM_GRASS.get(),
                ModItems.CLAY_BLUE_GRASS.get(),
                ModItems.CLAY_GRAY_GRASS.get(),
                ModItems.CLAY_WHITE_GRASS.get(),
                ModItems.CLAY_RED_GRASS.get(),
                ModItems.GRASS_SMALL.get(),
                ModItems.GRASS_MEDIUM.get(),
                ModItems.GRASS_TALL.get(),
                ModItems.HIGH_DENSE_GRASS.get(),
                ModItems.DENSE_GRASS.get());
    }
}
