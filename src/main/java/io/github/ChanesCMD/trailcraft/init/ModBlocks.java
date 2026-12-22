package io.github.ChanesCMD.trailcraft.init;

import net.minecraft.util.ColorRGBA;
import net.minecraft.resources.ResourceLocation;
import io.github.ChanesCMD.trailcraft.ore.Rock;
import java.util.EnumMap;
import java.util.Map;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import io.github.ChanesCMD.trailcraft.block.FeatherBlock;
import io.github.ChanesCMD.trailcraft.block.CellarEarthBlock;
import io.github.ChanesCMD.trailcraft.block.PebbleBlock;
import io.github.ChanesCMD.trailcraft.block.SupportBlock;
import io.github.ChanesCMD.trailcraft.block.CoalBurnerBlock;
import io.github.ChanesCMD.trailcraft.pipe.ReinforcedPipeBlock;
import io.github.ChanesCMD.trailcraft.block.WaterBarrelBlock;
import io.github.ChanesCMD.trailcraft.block.plant.SeaweedBlock;
import io.github.ChanesCMD.trailcraft.block.plant.SugarBeetBlock;
import io.github.ChanesCMD.trailcraft.block.plant.TallSeaweedBlock;
import io.github.ChanesCMD.trailcraft.block.plant.TallSeaweedPlantBlock;
import io.github.ChanesCMD.trailcraft.block.plant.TrailCactusBlock;
import io.github.ChanesCMD.trailcraft.block.plant.TrailCocoaBlock;
import io.github.ChanesCMD.trailcraft.block.plant.TrailCropBlock;
import io.github.ChanesCMD.trailcraft.block.plant.TrailSugarCaneBlock;
import io.github.ChanesCMD.trailcraft.block.StrawBedBlock;
import io.github.ChanesCMD.trailcraft.block.BackpackBlock;
import io.github.ChanesCMD.trailcraft.block.TurfBlock;
import io.github.ChanesCMD.trailcraft.block.GraveBlock;
import io.github.ChanesCMD.trailcraft.block.ChoppingStumpBlock;
import io.github.ChanesCMD.trailcraft.block.TrailCampfireBlock;
import io.github.ChanesCMD.trailcraft.block.BerryBushBlock;
import io.github.ChanesCMD.trailcraft.block.GardenBedBlock;
import io.github.ChanesCMD.trailcraft.block.JuteCropBlock;
import io.github.ChanesCMD.trailcraft.farm.Farm;
import net.minecraft.world.level.block.DoublePlantBlock;
import net.minecraft.world.level.block.HayBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.ColoredFallingBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.PushReaction;
import io.github.ChanesCMD.trailcraft.block.GrassPlantBlock;
import io.github.ChanesCMD.trailcraft.block.CattailBlock;
import io.github.ChanesCMD.trailcraft.block.ColumbineBlock;
import io.github.ChanesCMD.trailcraft.block.HydrillaBlock;
import io.github.ChanesCMD.trailcraft.block.HydrillaPlantBlock;
import io.github.ChanesCMD.trailcraft.block.PlantPetalsBlock;
import io.github.ChanesCMD.trailcraft.block.StoneAnvilBlock;
import io.github.ChanesCMD.trailcraft.block.CellarShelfBlock;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.state.properties.BlockSetType;
import io.github.ChanesCMD.trailcraft.block.ThermometerBlock;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;
import io.github.ChanesCMD.trailcraft.TrailCraft;

public class ModBlocks {
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(TrailCraft.MODID);

    // === КАМНИ (12 блоков) ===
    public static final DeferredBlock<Block> ANDESITE = BLOCKS.registerSimpleBlock("andesite",
            BlockBehaviour.Properties.of().mapColor(MapColor.STONE).strength(3.0f, 12.0f).requiresCorrectToolForDrops().sound(SoundType.STONE));


    public static final DeferredBlock<Block> CHALK = BLOCKS.registerSimpleBlock("chalk",
            BlockBehaviour.Properties.of().mapColor(MapColor.SNOW).strength(0.8f, 3.2f).requiresCorrectToolForDrops().sound(SoundType.STONE));

    public static final DeferredBlock<Block> DIORITE = BLOCKS.registerSimpleBlock("diorite",
            BlockBehaviour.Properties.of().mapColor(MapColor.STONE).strength(3.0f, 12.0f).requiresCorrectToolForDrops().sound(SoundType.STONE));

    public static final DeferredBlock<Block> DOLOMITE = BLOCKS.registerSimpleBlock("dolomite",
            BlockBehaviour.Properties.of().mapColor(MapColor.STONE).strength(2.5f, 10.0f).requiresCorrectToolForDrops().sound(SoundType.STONE));

    public static final DeferredBlock<Block> GABBRO = BLOCKS.registerSimpleBlock("gabbro",
            BlockBehaviour.Properties.of().mapColor(MapColor.STONE).strength(4.0f, 16.0f).requiresCorrectToolForDrops().sound(SoundType.STONE));

    public static final DeferredBlock<Block> GRANITE = BLOCKS.registerSimpleBlock("granite",
            BlockBehaviour.Properties.of().mapColor(MapColor.STONE).strength(3.5f, 14.0f).requiresCorrectToolForDrops().sound(SoundType.STONE));

    public static final DeferredBlock<Block> GRAY_GRANITE = BLOCKS.registerSimpleBlock("gray_granite",
            BlockBehaviour.Properties.of().mapColor(MapColor.STONE).strength(3.5f, 14.0f).requiresCorrectToolForDrops().sound(SoundType.STONE));

    /** Свойства булыжника и плиты чужих пород (известняк — create:limestone, базальт — minecraft:basalt, ore/Rock). */
    private static BlockBehaviour.Properties foreignRockProps(Rock rock) {
        return rock == Rock.BASALT
                ? BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BLACK).strength(4.0f, 16.0f).requiresCorrectToolForDrops().sound(SoundType.STONE)
                : BlockBehaviour.Properties.of().mapColor(MapColor.SAND).strength(2.0f, 8.0f).requiresCorrectToolForDrops().sound(SoundType.STONE);
    }

    public static final DeferredBlock<Block> MARBLE = BLOCKS.registerSimpleBlock("marble",
            BlockBehaviour.Properties.of().mapColor(MapColor.SNOW).strength(2.5f, 10.0f).requiresCorrectToolForDrops().sound(SoundType.STONE));

    public static final DeferredBlock<Block> SANDSTONE = BLOCKS.registerSimpleBlock("sandstone",
            BlockBehaviour.Properties.of().mapColor(MapColor.SAND).strength(1.0f, 4.0f).requiresCorrectToolForDrops().sound(SoundType.STONE));

    public static final DeferredBlock<Block> SHALE = BLOCKS.registerSimpleBlock("shale",
            BlockBehaviour.Properties.of().mapColor(MapColor.STONE).strength(1.5f, 6.0f).requiresCorrectToolForDrops().sound(SoundType.STONE));

    // === БАЗОВЫЕ БЛОКИ (9 блоков) ===
    public static final DeferredBlock<Block> ZHELTOZEM = BLOCKS.registerSimpleBlock("zheltozem",
            BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_YELLOW).strength(0.5f).sound(SoundType.GRAVEL));

    public static final DeferredBlock<Block> BUROZEM = BLOCKS.registerSimpleBlock("burozem",
            BlockBehaviour.Properties.of().mapColor(MapColor.DIRT).strength(0.5f).sound(SoundType.GRAVEL));

    public static final DeferredBlock<Block> CHERNOZEM = BLOCKS.registerSimpleBlock("chernozem",
            BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BLACK).strength(0.5f).sound(SoundType.GRAVEL));

    public static final DeferredBlock<Block> LOAM = BLOCKS.registerSimpleBlock("loam",
            BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_LIGHT_GRAY).strength(0.5f).sound(SoundType.GRAVEL));

    public static final DeferredBlock<Block> CLAY_WHITE = BLOCKS.registerSimpleBlock("clay_white",
            BlockBehaviour.Properties.of().mapColor(MapColor.SNOW).strength(0.6f).sound(SoundType.GRAVEL));

    public static final DeferredBlock<Block> CLAY_BLUE = BLOCKS.registerSimpleBlock("clay_blue",
            BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_LIGHT_BLUE).strength(0.6f).sound(SoundType.GRAVEL));

    public static final DeferredBlock<Block> CLAY_RED = BLOCKS.registerSimpleBlock("clay_red",
            BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_RED).strength(0.6f).sound(SoundType.GRAVEL));

    public static final DeferredBlock<Block> CLAY_GRAY = BLOCKS.registerSimpleBlock("clay_gray",
            BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GRAY).strength(0.6f).sound(SoundType.GRAVEL));

    public static final DeferredBlock<Block> PEAT = BLOCKS.registerSimpleBlock("peat",
            BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BROWN).strength(0.5f).sound(SoundType.GRAVEL));

    /** Стационарный градусник: ПКМ показывает точную температуру в этой точке. */
    public static final DeferredBlock<Block> THERMOMETER = BLOCKS.registerBlock("thermometer", ThermometerBlock::new,
            BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(0.6f).sound(SoundType.METAL));

    // === ТРАВЯНЫЕ ПАРЫ (9 блоков): дёрн на почве, зарастает соседнюю почву и отмирает под блоком (TurfBlock) ===
    public static final DeferredBlock<Block> ZHELTOZEM_GRASS = BLOCKS.registerBlock("zheltozem_grass", props -> new TurfBlock(props, ZHELTOZEM),
            BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_YELLOW).strength(0.5f).sound(SoundType.GRASS).randomTicks());

    public static final DeferredBlock<Block> BUROZEM_GRASS = BLOCKS.registerBlock("burozem_grass", props -> new TurfBlock(props, BUROZEM),
            BlockBehaviour.Properties.of().mapColor(MapColor.DIRT).strength(0.5f).sound(SoundType.GRASS).randomTicks());

    public static final DeferredBlock<Block> CHERNOZEM_GRASS = BLOCKS.registerBlock("chernozem_grass", props -> new TurfBlock(props, CHERNOZEM),
            BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BLACK).strength(0.5f).sound(SoundType.GRASS).randomTicks());

    public static final DeferredBlock<Block> LOAM_GRASS = BLOCKS.registerBlock("loam_grass", props -> new TurfBlock(props, LOAM),
            BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_LIGHT_GRAY).strength(0.5f).sound(SoundType.GRASS).randomTicks());

    public static final DeferredBlock<Block> CLAY_WHITE_GRASS = BLOCKS.registerBlock("clay_white_grass", props -> new TurfBlock(props, CLAY_WHITE),
            BlockBehaviour.Properties.of().mapColor(MapColor.SNOW).strength(0.6f).sound(SoundType.GRASS).randomTicks());

    public static final DeferredBlock<Block> CLAY_BLUE_GRASS = BLOCKS.registerBlock("clay_blue_grass", props -> new TurfBlock(props, CLAY_BLUE),
            BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_LIGHT_BLUE).strength(0.6f).sound(SoundType.GRASS).randomTicks());

    public static final DeferredBlock<Block> CLAY_RED_GRASS = BLOCKS.registerBlock("clay_red_grass", props -> new TurfBlock(props, CLAY_RED),
            BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_RED).strength(0.6f).sound(SoundType.GRASS).randomTicks());

    public static final DeferredBlock<Block> CLAY_GRAY_GRASS = BLOCKS.registerBlock("clay_gray_grass", props -> new TurfBlock(props, CLAY_GRAY),
            BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GRAY).strength(0.6f).sound(SoundType.GRASS).randomTicks());

    public static final DeferredBlock<Block> PEAT_GRASS = BLOCKS.registerBlock("peat_grass", props -> new TurfBlock(props, PEAT),
            BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BROWN).strength(0.5f).sound(SoundType.GRASS).randomTicks());

    // === ГРЯДКИ (3 блока): вспахиваются тяпкой из почвы или дёрна, без воды пересыхают в свою почву (GardenBedBlock) ===
    public static final DeferredBlock<Block> ZHELTOZEM_FARMLAND = registerFarmland("zheltozem_farmland", ZHELTOZEM,
            Farm.ZHELTOZEM_GROWTH, MapColor.COLOR_YELLOW);
    public static final DeferredBlock<Block> BUROZEM_FARMLAND = registerFarmland("burozem_farmland", BUROZEM,
            Farm.BUROZEM_GROWTH, MapColor.DIRT);
    public static final DeferredBlock<Block> CHERNOZEM_FARMLAND = registerFarmland("chernozem_farmland", CHERNOZEM,
            Farm.CHERNOZEM_GROWTH, MapColor.COLOR_BLACK);

    // === ПЕСОК (4 блока) ===
    public static final DeferredBlock<Block> SAND_WHITE = BLOCKS.registerBlock("sand_white",
            props -> new ColoredFallingBlock(new ColorRGBA(0xE6E4DC), props),
            BlockBehaviour.Properties.of().mapColor(MapColor.SAND).strength(0.5f).sound(SoundType.SAND));

    public static final DeferredBlock<Block> SAND_YELLOW = BLOCKS.registerBlock("sand_yellow",
            props -> new ColoredFallingBlock(new ColorRGBA(0xDAD0A2), props),
            BlockBehaviour.Properties.of().mapColor(MapColor.SAND).strength(0.5f).sound(SoundType.SAND));

    public static final DeferredBlock<Block> SAND_GRAY = BLOCKS.registerBlock("sand_gray",
            props -> new ColoredFallingBlock(new ColorRGBA(0x4F4F52), props),
            BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GRAY).strength(0.5f).sound(SoundType.SAND));

    public static final DeferredBlock<Block> SAND_RED = BLOCKS.registerBlock("sand_red",
            props -> new ColoredFallingBlock(new ColorRGBA(0xCF987B), props),
            BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_ORANGE).strength(0.5f).sound(SoundType.SAND));

    // === ИЛ (1 блок) ===
    public static final DeferredBlock<Block> SILT = BLOCKS.registerSimpleBlock("silt",
            BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GRAY).strength(0.5f).sound(SoundType.GRAVEL));

    // === ГРАВИЙ ИЗ ПОРОД (12 блоков, падает как обычный гравий; добывается только киркой) ===
    public static final DeferredBlock<Block> ANDESITE_GRAVEL = BLOCKS.registerBlock("andesite_gravel",
            props -> new ColoredFallingBlock(new ColorRGBA(0x838382), props),
            BlockBehaviour.Properties.of().mapColor(MapColor.STONE).strength(0.6f).sound(SoundType.GRAVEL).requiresCorrectToolForDrops());

    public static final DeferredBlock<Block> BASALT_GRAVEL = BLOCKS.registerBlock("basalt_gravel",
            props -> new ColoredFallingBlock(new ColorRGBA(0x46464B), props),
            BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BLACK).strength(0.6f).sound(SoundType.GRAVEL).requiresCorrectToolForDrops());

    public static final DeferredBlock<Block> CHALK_GRAVEL = BLOCKS.registerBlock("chalk_gravel",
            props -> new ColoredFallingBlock(new ColorRGBA(0xE2E1DB), props),
            BlockBehaviour.Properties.of().mapColor(MapColor.SNOW).strength(0.6f).sound(SoundType.GRAVEL).requiresCorrectToolForDrops());

    public static final DeferredBlock<Block> DIORITE_GRAVEL = BLOCKS.registerBlock("diorite_gravel",
            props -> new ColoredFallingBlock(new ColorRGBA(0xB4B4B4), props),
            BlockBehaviour.Properties.of().mapColor(MapColor.STONE).strength(0.6f).sound(SoundType.GRAVEL).requiresCorrectToolForDrops());

    public static final DeferredBlock<Block> DOLOMITE_GRAVEL = BLOCKS.registerBlock("dolomite_gravel",
            props -> new ColoredFallingBlock(new ColorRGBA(0xCBC5BA), props),
            BlockBehaviour.Properties.of().mapColor(MapColor.STONE).strength(0.6f).sound(SoundType.GRAVEL).requiresCorrectToolForDrops());

    public static final DeferredBlock<Block> GABBRO_GRAVEL = BLOCKS.registerBlock("gabbro_gravel",
            props -> new ColoredFallingBlock(new ColorRGBA(0x414644), props),
            BlockBehaviour.Properties.of().mapColor(MapColor.STONE).strength(0.6f).sound(SoundType.GRAVEL).requiresCorrectToolForDrops());

    public static final DeferredBlock<Block> GRANITE_GRAVEL = BLOCKS.registerBlock("granite_gravel",
            props -> new ColoredFallingBlock(new ColorRGBA(0x966958), props),
            BlockBehaviour.Properties.of().mapColor(MapColor.STONE).strength(0.6f).sound(SoundType.GRAVEL).requiresCorrectToolForDrops());

    public static final DeferredBlock<Block> GRAY_GRANITE_GRAVEL = BLOCKS.registerBlock("gray_granite_gravel",
            props -> new ColoredFallingBlock(new ColorRGBA(0x5B5553), props),
            BlockBehaviour.Properties.of().mapColor(MapColor.STONE).strength(0.6f).sound(SoundType.GRAVEL).requiresCorrectToolForDrops());

    public static final DeferredBlock<Block> LIMESTONE_GRAVEL = BLOCKS.registerBlock("limestone_gravel",
            props -> new ColoredFallingBlock(new ColorRGBA(0xCFC39A), props),
            BlockBehaviour.Properties.of().mapColor(MapColor.SAND).strength(0.6f).sound(SoundType.GRAVEL).requiresCorrectToolForDrops());

    public static final DeferredBlock<Block> MARBLE_GRAVEL = BLOCKS.registerBlock("marble_gravel",
            props -> new ColoredFallingBlock(new ColorRGBA(0xC1C4C9), props),
            BlockBehaviour.Properties.of().mapColor(MapColor.SNOW).strength(0.6f).sound(SoundType.GRAVEL).requiresCorrectToolForDrops());

    public static final DeferredBlock<Block> SANDSTONE_GRAVEL = BLOCKS.registerBlock("sandstone_gravel",
            props -> new ColoredFallingBlock(new ColorRGBA(0xB9996F), props),
            BlockBehaviour.Properties.of().mapColor(MapColor.SAND).strength(0.6f).sound(SoundType.GRAVEL).requiresCorrectToolForDrops());

    public static final DeferredBlock<Block> SHALE_GRAVEL = BLOCKS.registerBlock("shale_gravel",
            props -> new ColoredFallingBlock(new ColorRGBA(0x575B62), props),
            BlockBehaviour.Properties.of().mapColor(MapColor.STONE).strength(0.6f).sound(SoundType.GRAVEL).requiresCorrectToolForDrops());

    // === БУЛЫЖНИК ИЗ ПОРОД (12 блоков, свойства — как у своей породы): нижние две трети обвала (collapse/Collapse) ===
    public static final Map<Rock, DeferredBlock<Block>> COBBLESTONES = new EnumMap<>(Rock.class);
    static {
        for (Rock rock : Rock.values()) {
            DeferredBlock<Block> stone = DeferredBlock.createBlock(ResourceLocation.fromNamespaceAndPath(TrailCraft.MODID, rock.getSerializedName()));
            COBBLESTONES.put(rock, BLOCKS.register(rock.getSerializedName() + "_cobblestone",
                    () -> new Block(rock.isForeign() ? foreignRockProps(rock) : BlockBehaviour.Properties.ofFullCopy(stone.get()))));
        }
    }

    // === ПЛИТЫ ИЗ ПОРОД (12 блоков, свойства — как у своей породы): шпалы ж/д пути Create (тэг #create:sleepers) ===
    public static final Map<Rock, DeferredBlock<SlabBlock>> SLABS = new EnumMap<>(Rock.class);
    static {
        for (Rock rock : Rock.values()) {
            DeferredBlock<Block> stone = DeferredBlock.createBlock(ResourceLocation.fromNamespaceAndPath(TrailCraft.MODID, rock.getSerializedName()));
            SLABS.put(rock, BLOCKS.register(rock.getSerializedName() + "_slab",
                    () -> new SlabBlock(rock.isForeign() ? foreignRockProps(rock) : BlockBehaviour.Properties.ofFullCopy(stone.get()))));
        }
    }

    // === КАМЕШКИ (12 блоков, 3x5x2 пикселя) ===
    public static final DeferredBlock<Block> ANDESITE_PEBBLE = BLOCKS.registerBlock("andesite_pebble", PebbleBlock::new,
            BlockBehaviour.Properties.of().mapColor(MapColor.STONE).strength(0.2f).sound(SoundType.STONE).noCollission().noOcclusion().pushReaction(PushReaction.DESTROY));

    public static final DeferredBlock<Block> BASALT_PEBBLE = BLOCKS.registerBlock("basalt_pebble", PebbleBlock::new,
            BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BLACK).strength(0.2f).sound(SoundType.STONE).noCollission().noOcclusion().pushReaction(PushReaction.DESTROY));

    public static final DeferredBlock<Block> CHALK_PEBBLE = BLOCKS.registerBlock("chalk_pebble", PebbleBlock::new,
            BlockBehaviour.Properties.of().mapColor(MapColor.SNOW).strength(0.2f).sound(SoundType.STONE).noCollission().noOcclusion().pushReaction(PushReaction.DESTROY));

    public static final DeferredBlock<Block> DIORITE_PEBBLE = BLOCKS.registerBlock("diorite_pebble", PebbleBlock::new,
            BlockBehaviour.Properties.of().mapColor(MapColor.STONE).strength(0.2f).sound(SoundType.STONE).noCollission().noOcclusion().pushReaction(PushReaction.DESTROY));

    public static final DeferredBlock<Block> DOLOMITE_PEBBLE = BLOCKS.registerBlock("dolomite_pebble", PebbleBlock::new,
            BlockBehaviour.Properties.of().mapColor(MapColor.STONE).strength(0.2f).sound(SoundType.STONE).noCollission().noOcclusion().pushReaction(PushReaction.DESTROY));

    public static final DeferredBlock<Block> GABBRO_PEBBLE = BLOCKS.registerBlock("gabbro_pebble", PebbleBlock::new,
            BlockBehaviour.Properties.of().mapColor(MapColor.STONE).strength(0.2f).sound(SoundType.STONE).noCollission().noOcclusion().pushReaction(PushReaction.DESTROY));

    public static final DeferredBlock<Block> GRANITE_PEBBLE = BLOCKS.registerBlock("granite_pebble", PebbleBlock::new,
            BlockBehaviour.Properties.of().mapColor(MapColor.STONE).strength(0.2f).sound(SoundType.STONE).noCollission().noOcclusion().pushReaction(PushReaction.DESTROY));

    public static final DeferredBlock<Block> GRAY_GRANITE_PEBBLE = BLOCKS.registerBlock("gray_granite_pebble", PebbleBlock::new,
            BlockBehaviour.Properties.of().mapColor(MapColor.STONE).strength(0.2f).sound(SoundType.STONE).noCollission().noOcclusion().pushReaction(PushReaction.DESTROY));

    public static final DeferredBlock<Block> LIMESTONE_PEBBLE = BLOCKS.registerBlock("limestone_pebble", PebbleBlock::new,
            BlockBehaviour.Properties.of().mapColor(MapColor.SAND).strength(0.2f).sound(SoundType.STONE).noCollission().noOcclusion().pushReaction(PushReaction.DESTROY));

    public static final DeferredBlock<Block> MARBLE_PEBBLE = BLOCKS.registerBlock("marble_pebble", PebbleBlock::new,
            BlockBehaviour.Properties.of().mapColor(MapColor.SNOW).strength(0.2f).sound(SoundType.STONE).noCollission().noOcclusion().pushReaction(PushReaction.DESTROY));

    public static final DeferredBlock<Block> SANDSTONE_PEBBLE = BLOCKS.registerBlock("sandstone_pebble", PebbleBlock::new,
            BlockBehaviour.Properties.of().mapColor(MapColor.SAND).strength(0.2f).sound(SoundType.STONE).noCollission().noOcclusion().pushReaction(PushReaction.DESTROY));

    public static final DeferredBlock<Block> SHALE_PEBBLE = BLOCKS.registerBlock("shale_pebble", PebbleBlock::new,
            BlockBehaviour.Properties.of().mapColor(MapColor.STONE).strength(0.2f).sound(SoundType.STONE).noCollission().noOcclusion().pushReaction(PushReaction.DESTROY));

    /** Упавшая ветка на земле. Своего предмета нет: ставится и выпадает как ветка (stick_branch). */
    public static final DeferredBlock<Block> FALLEN_BRANCH = BLOCKS.registerBlock("fallen_branch", PebbleBlock::new,
            BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).instabreak().sound(SoundType.WOOD).noCollission().noOcclusion().ignitedByLava().pushReaction(PushReaction.DESTROY));

    /** Перо, лежащее на земле (как кремень/камушек); под снегом скрыто blockstate. */
    public static final DeferredBlock<FeatherBlock> FEATHER = BLOCKS.registerBlock("feather", FeatherBlock::new,
            BlockBehaviour.Properties.of().mapColor(MapColor.SNOW).strength(0.1f).sound(SoundType.WOOL)
                    .noCollission().noOcclusion().pushReaction(PushReaction.DESTROY));

    /** Пень для рубки: бревно на нём раскалывается топором на 4 тонких ({@link ChoppingStumpBlock#THIN_LOGS}). */
    public static final DeferredBlock<Block> CHOPPING_STUMP = BLOCKS.registerBlock("chopping_stump", ChoppingStumpBlock::new,
            BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).strength(2.0f).sound(SoundType.WOOD).ignitedByLava());

    /** Костёр: зола и 0–4 тонких бревна; светит тем ярче, чем больше брёвен горит. Лут — в коде (TrailCampfireBlock). */
    public static final DeferredBlock<TrailCampfireBlock> CAMPFIRE = BLOCKS.registerBlock("campfire", TrailCampfireBlock::new,
            BlockBehaviour.Properties.of().mapColor(MapColor.PODZOL).strength(0.5f).sound(SoundType.WOOD).noOcclusion()
                    .noLootTable().pushReaction(PushReaction.DESTROY)
                    .lightLevel(state -> state.getValue(TrailCampfireBlock.LIT) ? 11 + state.getValue(TrailCampfireBlock.LOGS) : 0));

    /** Блок соломы (4 соломы): как ванильный тюк сена — ставится по осям, гасит урон от падения. */
    public static final DeferredBlock<Block> STRAW_BLOCK = BLOCKS.registerBlock("straw_block", HayBlock::new,
            BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_YELLOW).strength(0.5f).sound(SoundType.GRASS).ignitedByLava());

    /** Слой древесного угля: 1–16 слоёв по 1 пикселю; 16 слоёв = 32 угля. */
    public static final DeferredBlock<io.github.ChanesCMD.trailcraft.block.CharcoalLayerBlock> CHARCOAL_LAYER =
            BLOCKS.registerBlock("charcoal_layer", io.github.ChanesCMD.trailcraft.block.CharcoalLayerBlock::new,
                    BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BLACK).strength(0.2f).sound(SoundType.GRAVEL)
                            .noOcclusion().noLootTable());

    /** Блок каменного угля (9 угля): топливо угольной горелки. */
    public static final DeferredBlock<Block> BITUMINOUS_COAL_BLOCK = BLOCKS.registerSimpleBlock("bituminous_coal_block",
            BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BLACK).strength(5.0f, 6.0f).requiresCorrectToolForDrops().sound(SoundType.STONE));
    /** Угольная горелка: слабая горелка всполоха — нагрев для чаши Create, пока горит уголь (CoalBurnerBlock). */
    /** Поленница (block/LogPileBlock): без предмета — создаётся Shift + ПКМ бревном по земле. */
    public static final DeferredBlock<io.github.ChanesCMD.trailcraft.block.LogPileBlock> LOG_PILE = BLOCKS.registerBlock("log_pile",
            io.github.ChanesCMD.trailcraft.block.LogPileBlock::new,
            BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).strength(1.5f).sound(SoundType.WOOD).noOcclusion()
                    .ignitedByLava().noLootTable());

    public static final DeferredBlock<CoalBurnerBlock> COAL_BURNER = BLOCKS.registerBlock("coal_burner", CoalBurnerBlock::new,
            BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(3.0f, 6.0f).sound(SoundType.METAL).noOcclusion()
                    .lightLevel(state -> CoalBurnerBlock.isLit(state) ? 10 : 0));

    /** Укреплённая труба: труба Create из прочных листов, лава её не прожигает (pipe/LavaPipes). */
    public static final DeferredBlock<ReinforcedPipeBlock> REINFORCED_FLUID_PIPE = BLOCKS.registerBlock("reinforced_fluid_pipe",
            ReinforcedPipeBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(2.0f, 6.0f)
                    .sound(SoundType.NETHERITE_BLOCK).forceSolidOn().noOcclusion());
    /** Она же с окошком (ключом из укреплённой трубы) и в медном корпусе — как у трубы Create (pipe/ReinforcedPipes). */
    public static final DeferredBlock<io.github.ChanesCMD.trailcraft.pipe.ReinforcedGlassPipeBlock> REINFORCED_GLASS_FLUID_PIPE =
            BLOCKS.registerBlock("reinforced_glass_fluid_pipe", io.github.ChanesCMD.trailcraft.pipe.ReinforcedGlassPipeBlock::new,
                    BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(2.0f, 6.0f)
                            .sound(SoundType.NETHERITE_BLOCK).forceSolidOn().noOcclusion());
    public static final DeferredBlock<io.github.ChanesCMD.trailcraft.pipe.ReinforcedEncasedPipeBlock> REINFORCED_ENCASED_FLUID_PIPE =
            BLOCKS.registerBlock("reinforced_encased_fluid_pipe", io.github.ChanesCMD.trailcraft.pipe.ReinforcedEncasedPipeBlock::new,
                    BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(2.0f, 6.0f)
                            .sound(SoundType.NETHERITE_BLOCK).noOcclusion());

    /** Бочка — хранилище воды (WaterBarrelBlock); трубы Create качают из неё и в неё. */
    public static final DeferredBlock<WaterBarrelBlock> WATER_BARREL = BLOCKS.registerBlock("water_barrel", WaterBarrelBlock::new,
            BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).strength(2.5f).sound(SoundType.WOOD).ignitedByLava().noOcclusion());

    /** Кровать из соломы: только точка возрождения, спать нельзя (StrawBedBlock). */
    public static final DeferredBlock<Block> STRAW_BED = BLOCKS.registerBlock("straw_bed", StrawBedBlock::new,
            BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_YELLOW).strength(0.4f).sound(SoundType.GRASS).noOcclusion()
                    .ignitedByLava().pushReaction(PushReaction.DESTROY));

    // === СВОИ РАСТЕНИЯ (block/plant/, scripts/gen_plants.py) ===
    /** Водоросль на дне рек и моря; сушёная — для ремней и воронок Create. */
    public static final DeferredBlock<SeaweedBlock> SEAWEED = BLOCKS.registerBlock("seaweed", SeaweedBlock::new,
            BlockBehaviour.Properties.of().mapColor(MapColor.WATER).replaceable().noCollission().instabreak()
                    .sound(SoundType.WET_GRASS).pushReaction(PushReaction.DESTROY));
    /** Длинная водоросль (как ламинария): верхний блок, растёт вверх. */
    public static final DeferredBlock<TallSeaweedBlock> TALL_SEAWEED = BLOCKS.registerBlock("tall_seaweed", TallSeaweedBlock::new,
            BlockBehaviour.Properties.of().mapColor(MapColor.WATER).replaceable().noCollission().instabreak()
                    .sound(SoundType.WET_GRASS).pushReaction(PushReaction.DESTROY));
    /** Стебель длинной водоросли: без предмета, ставится только ростом и генерацией. */
    public static final DeferredBlock<TallSeaweedPlantBlock> TALL_SEAWEED_PLANT =
            BLOCKS.registerBlock("tall_seaweed_plant", TallSeaweedPlantBlock::new,
                    BlockBehaviour.Properties.of().mapColor(MapColor.WATER).replaceable().noCollission().instabreak()
                            .sound(SoundType.WET_GRASS).pushReaction(PushReaction.DESTROY));
    /** Наш факел: горит слабее ванильного, получается из обработанной палки в костре. */
    public static final DeferredBlock<Block> TORCH = BLOCKS.registerBlock("torch",
            io.github.ChanesCMD.trailcraft.block.TrailTorchBlock::new,
            net.minecraft.world.level.block.state.BlockBehaviour.Properties.of()
                    .mapColor(net.minecraft.world.level.material.MapColor.WOOD)
                    .noCollission().instabreak().lightLevel(state -> 11)
                    .sound(net.minecraft.world.level.block.SoundType.WOOD));

    /** Настенный вариант нашего факела (предмет один — вешается на стену сам). */
    public static final DeferredBlock<Block> WALL_TORCH = BLOCKS.registerBlock("wall_torch",
            io.github.ChanesCMD.trailcraft.block.TrailWallTorchBlock::new,
            net.minecraft.world.level.block.state.BlockBehaviour.Properties.of()
                    .mapColor(net.minecraft.world.level.material.MapColor.WOOD)
                    .noCollission().instabreak().lightLevel(state -> 11)
                    .sound(net.minecraft.world.level.block.SoundType.WOOD));

    /** Корнистые зёмы: почва с корнями (наложение как у ванильного rooted_dirt), растут под деревьями азалии. */
    public static final DeferredBlock<Block> ROOTED_ZELTOZEM = BLOCKS.registerSimpleBlock("rooted_zheltozem",
            BlockBehaviour.Properties.ofFullCopy(Blocks.ROOTED_DIRT));
    public static final DeferredBlock<Block> ROOTED_BUROZEM = BLOCKS.registerSimpleBlock("rooted_burozem",
            BlockBehaviour.Properties.ofFullCopy(Blocks.ROOTED_DIRT));
    public static final DeferredBlock<Block> ROOTED_CHERNOZEM = BLOCKS.registerSimpleBlock("rooted_chernozem",
            BlockBehaviour.Properties.ofFullCopy(Blocks.ROOTED_DIRT));
    public static final DeferredBlock<Block> DRIED_SEAWEED_BLOCK = BLOCKS.registerSimpleBlock("dried_seaweed_block",
            BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GREEN).strength(0.5f, 2.5f).sound(SoundType.GRASS));
    /** Кактус пустынь. */
    public static final DeferredBlock<TrailCactusBlock> CACTUS = BLOCKS.registerBlock("cactus", TrailCactusBlock::new,
            BlockBehaviour.Properties.of().mapColor(MapColor.PLANT).randomTicks().strength(0.4f).sound(SoundType.WOOL)
                    .pushReaction(PushReaction.DESTROY));
    /** Сахарный тростник у воды. */
    public static final DeferredBlock<TrailSugarCaneBlock> SUGAR_CANE = BLOCKS.registerBlock("sugar_cane", TrailSugarCaneBlock::new,
            BlockBehaviour.Properties.of().mapColor(MapColor.PLANT).noCollission().randomTicks().instabreak()
                    .sound(SoundType.GRASS).pushReaction(PushReaction.DESTROY));
    /** Посевы пшеницы и сахарной свёклы. Своих предметов нет: ставятся и выпадают как семена. */
    public static final DeferredBlock<TrailCropBlock> WHEAT = BLOCKS.registerBlock("wheat",
            props -> new TrailCropBlock(ModItems.WHEAT_SEEDS, props), cropProps());
    public static final DeferredBlock<SugarBeetBlock> SUGAR_BEET = BLOCKS.registerBlock("sugar_beets",
            props -> new SugarBeetBlock(ModItems.SUGAR_BEET_SEEDS, props), cropProps());
    /** Стручки какао на пальме и эбеновом дереве. Ставятся и выпадают как какао-бобы. */
    public static final DeferredBlock<TrailCocoaBlock> COCOA = BLOCKS.registerBlock("cocoa", TrailCocoaBlock::new,
            BlockBehaviour.Properties.of().mapColor(MapColor.PLANT).randomTicks().strength(0.2f, 3.0f).sound(SoundType.WOOD)
                    .noOcclusion().pushReaction(PushReaction.DESTROY));

    // === ОПОРЫ (collapse/Collapse): стойка и перекладина, ставятся одним предметом (SupportItem) ===
    /** Деревянная опора держит породу и почву 9×5×9 вокруг себя в раме, 3×5×3 — одна. */
    public static final DeferredBlock<SupportBlock> WOODEN_SUPPORT = registerSupport("wooden_support", false, 4, 1, 2, woodSupportProps());
    public static final DeferredBlock<SupportBlock> WOODEN_SUPPORT_BEAM = registerSupport("wooden_support_beam", true, 4, 1, 2, woodSupportProps());
    /** Железная опора держит 13×7×13 в раме, 5×7×5 — одна. */
    public static final DeferredBlock<SupportBlock> IRON_SUPPORT = registerSupport("iron_support", false, 6, 2, 3, ironSupportProps());
    public static final DeferredBlock<SupportBlock> IRON_SUPPORT_BEAM = registerSupport("iron_support_beam", true, 6, 2, 3, ironSupportProps());

    /** Кремень на земле. Своего предмета у блока нет: ставится и выпадает как предмет trailcraft:flint. */
    public static final DeferredBlock<Block> FLINT_PEBBLE = BLOCKS.registerBlock("flint_pebble", PebbleBlock::new,
            BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BLACK).strength(0.2f).sound(SoundType.STONE).noCollission().noOcclusion().pushReaction(PushReaction.DESTROY));

    // === РЮКЗАК И МОГИЛА ===
    /** Рюкзаки, стоящие на земле (выброшенные). Предметы — одноимённые в ModItems. */
    public static final DeferredBlock<Block> DUFFEL_BACKPACK = registerBackpack("duffel_backpack", MapColor.COLOR_GREEN);
    public static final DeferredBlock<Block> LEATHER_BACKPACK = registerBackpack("leather_backpack", MapColor.COLOR_BROWN);
    public static final DeferredBlock<Block> TACTICAL_BACKPACK = registerBackpack("tactical_backpack", MapColor.COLOR_GRAY);

    /** Могила с вещами умершего игрока. Не взрывается и не сдвигается поршнем. */
    public static final DeferredBlock<Block> GRAVE = BLOCKS.registerBlock("grave", GraveBlock::new,
            BlockBehaviour.Properties.of().mapColor(MapColor.STONE).strength(1.5f, 3600000.0f).sound(SoundType.STONE).noOcclusion().pushReaction(PushReaction.BLOCK)
                    .forceSolidOn());

    // === ТРАВА (3 блока, настоящие растения с крестообразной моделью) ===
    private static BlockBehaviour.Properties plantProps() {
        return BlockBehaviour.Properties.of()
                .mapColor(MapColor.GRASS)
                .replaceable()
                .noCollission()
                .instabreak()
                .sound(SoundType.GRASS)
                .pushReaction(PushReaction.DESTROY);
    }

    public static final DeferredBlock<Block> GRASS_SMALL = BLOCKS.registerBlock("grass_small",
            props -> new GrassPlantBlock(props, 6, true), plantProps().speedFactor(0.95f));

    public static final DeferredBlock<Block> GRASS_MEDIUM = BLOCKS.registerBlock("grass_medium",
            props -> new GrassPlantBlock(props, 10, true), plantProps().speedFactor(0.95f));

    public static final DeferredBlock<Block> GRASS_TALL = BLOCKS.registerBlock("grass_tall",
            props -> new GrassPlantBlock(props, 14, true), plantProps().speedFactor(0.95f));

    /** Густая трава в три блока высотой: три блока с текстурами top/middle/bottom; замедляет движение на 35 % (speedFactor 0.65). */
    public static final DeferredBlock<Block> HIGH_DENSE_GRASS = BLOCKS.registerBlock("high_dense_grass",
            io.github.ChanesCMD.trailcraft.block.HighDenseGrassBlock::new, plantProps().speedFactor(0.65f));

    // === ДИКИЕ РАСТЕНИЯ ===
    /** Ягодные кусты: ПКМ по кусту с ягодами — ягоды, сломанный куст даёт ветки. Морошка низкая. */
    public static final DeferredBlock<Block> CURRANT_BUSH = BLOCKS.registerBlock("currant_bush",
            props -> new BerryBushBlock(props, ModItems.CURRANT, 16), bushProps());
    public static final DeferredBlock<Block> CLOUDBERRY_BUSH = BLOCKS.registerBlock("cloudberry_bush",
            props -> new BerryBushBlock(props, ModItems.CLOUDBERRY, 9), bushProps());
    public static final DeferredBlock<Block> GOOSEBERRY_BUSH = BLOCKS.registerBlock("gooseberry_bush",
            props -> new BerryBushBlock(props, ModItems.GOOSEBERRY, 16), bushProps());
    public static final DeferredBlock<Block> BLACKBERRY_BUSH = BLOCKS.registerBlock("blackberry_bush",
            props -> new BerryBushBlock(props, ModItems.BLACKBERRY, 16), bushProps());

    /** Дикие морковь и картофель: с них падают ванильные морковь и картофель (сажаются только на грядку). */
    public static final DeferredBlock<Block> WILD_CARROT = BLOCKS.registerBlock("wild_carrot",
            props -> new GrassPlantBlock(props, 14), wildPlantProps());
    public static final DeferredBlock<Block> WILD_POTATO = BLOCKS.registerBlock("wild_potato",
            props -> new GrassPlantBlock(props, 12), wildPlantProps());

    /** Сорняки: просо, крапива, подорожник, полынь. */
    public static final DeferredBlock<Block> MILLET = BLOCKS.registerBlock("millet",
            props -> new GrassPlantBlock(props, 12), wildPlantProps());
    public static final DeferredBlock<Block> NETTLE = BLOCKS.registerBlock("nettle",
            props -> new GrassPlantBlock(props, 12), wildPlantProps());
    public static final DeferredBlock<Block> PLANTAIN = BLOCKS.registerBlock("plantain",
            props -> new GrassPlantBlock(props, 8), wildPlantProps());
    public static final DeferredBlock<Block> WORMWOOD = BLOCKS.registerBlock("wormwood",
            props -> new GrassPlantBlock(props, 14), wildPlantProps());

    /** Водосбор — только на глине. */
    public static final DeferredBlock<Block> COLUMBINE = BLOCKS.registerBlock("columbine",
            props -> new ColumbineBlock(props, 10), wildPlantProps());

    /** Рогоз — два блока из пресной воды. */
    public static final DeferredBlock<Block> CATTAIL = BLOCKS.registerBlock("cattail", CattailBlock::new, wildPlantProps());

    // === СОРНЯКИ ИЗ АРХИВА WEEDS_TEXTURES_16X16 ===
    /** Обычные травы: серая основа красится травой биома, цветки/колоски — overlay. */
    public static final DeferredBlock<Block> QUACKGRASS = BLOCKS.registerBlock("quackgrass",
            props -> new GrassPlantBlock(props, 12), wildPlantProps());
    public static final DeferredBlock<Block> ANNUAL_BLUEGRASS = BLOCKS.registerBlock("annual_bluegrass",
            props -> new GrassPlantBlock(props, 8), wildPlantProps());
    public static final DeferredBlock<Block> COLTSFOOT = BLOCKS.registerBlock("coltsfoot",
            props -> new GrassPlantBlock(props, 8), wildPlantProps());
    public static final DeferredBlock<Block> RAGWEED = BLOCKS.registerBlock("ragweed",
            props -> new GrassPlantBlock(props, 14), wildPlantProps());
    public static final DeferredBlock<Block> MUGWORT = BLOCKS.registerBlock("mugwort",
            props -> new GrassPlantBlock(props, 14), wildPlantProps());
    public static final DeferredBlock<Block> AMARANTH = BLOCKS.registerBlock("amaranth",
            props -> new GrassPlantBlock(props, 14), wildPlantProps());
    public static final DeferredBlock<Block> HORSEWEED = BLOCKS.registerBlock("horseweed",
            props -> new GrassPlantBlock(props, 14), wildPlantProps());
    public static final DeferredBlock<Block> SANDBUR = BLOCKS.registerBlock("sandbur",
            props -> new GrassPlantBlock(props, 6), wildPlantProps());
    public static final DeferredBlock<Block> PUNCTUREVINE = BLOCKS.registerBlock("puncturevine",
            props -> new GrassPlantBlock(props, 5), wildPlantProps());
    public static final DeferredBlock<Block> YARROW = BLOCKS.registerBlock("yarrow",
            props -> new GrassPlantBlock(props, 8), wildPlantProps());

    /** Ковровые растения по модели розовых лепестков (1–4 пучка). */
    public static final DeferredBlock<Block> CHICKWEED = BLOCKS.registerBlock("chickweed",
            PlantPetalsBlock::new, wildPlantProps().sound(SoundType.PINK_PETALS));
    public static final DeferredBlock<Block> PEARLWORT = BLOCKS.registerBlock("pearlwort",
            PlantPetalsBlock::new, wildPlantProps().sound(SoundType.PINK_PETALS));
    public static final DeferredBlock<Block> SPURGE = BLOCKS.registerBlock("spurge",
            PlantPetalsBlock::new, wildPlantProps().sound(SoundType.PINK_PETALS));

    /** Гидралла — подводное растение пресных водоёмов; верхняя голова, как у ламинарии. */
    public static final DeferredBlock<Block> HYDRALLA = BLOCKS.registerBlock("hydrilla", HydrillaBlock::new,
            wildPlantProps().sound(SoundType.WET_GRASS));
    /** Стебель гидраллы; без предмета, растёт под головой. */
    public static final DeferredBlock<HydrillaPlantBlock> HYDRALLA_PLANT =
            BLOCKS.registerBlock("hydrilla_plant", HydrillaPlantBlock::new,
                    BlockBehaviour.Properties.of().mapColor(MapColor.WATER).replaceable().noCollission().instabreak()
                            .sound(SoundType.WET_GRASS).pushReaction(PushReaction.DESTROY));

    /** Каменная наковальня: получается ударом каменного молотка по породе. */
    public static final DeferredBlock<Block> STONE_ANVIL = BLOCKS.registerBlock("stone_anvil", StoneAnvilBlock::new,
            BlockBehaviour.Properties.of().mapColor(MapColor.STONE).strength(2.0f, 6.0f).sound(SoundType.STONE)
                    .requiresCorrectToolForDrops());

    /** Дикий джут: в два блока высотой, с нижней половины падают джут и семена джута. */
    public static final DeferredBlock<Block> WILD_JUTE = BLOCKS.registerBlock("wild_jute", io.github.ChanesCMD.trailcraft.block.WildJuteBlock::new, wildPlantProps());
    /** Джунглевая трава: два блока, густая, замедляет движение на 35 % (speedFactor 0.65). */
    public static final DeferredBlock<Block> DENSE_GRASS = BLOCKS.registerBlock("dense_grass",
            io.github.ChanesCMD.trailcraft.block.JungleGrassBlock::new, wildPlantProps().speedFactor(0.65f));
    /** Посаженный джут (из семян, на грядке). Своего предмета нет: ставится и выпадает как семена (jute_seeds). */
    public static final DeferredBlock<Block> JUTE_CROP = BLOCKS.registerBlock("jute_crop", JuteCropBlock::new,
            BlockBehaviour.Properties.of().mapColor(MapColor.PLANT).noCollission().instabreak().sound(SoundType.CROP)
                    .pushReaction(PushReaction.DESTROY));

    private static BlockBehaviour.Properties bushProps() {
        return BlockBehaviour.Properties.of().mapColor(MapColor.PLANT).strength(0.2f).randomTicks().noCollission()
                .sound(SoundType.SWEET_BERRY_BUSH).pushReaction(PushReaction.DESTROY);
    }

    private static BlockBehaviour.Properties wildPlantProps() {
        // дикие растения (просо, крапива, подорожник, полынь, дикие морковь/картофель, джут, водосбор, рогоз)
        // замедляют движение на 10 %; у густой травы свой speedFactor перекрывает этот
        return BlockBehaviour.Properties.of().mapColor(MapColor.PLANT).noCollission().instabreak().sound(SoundType.GRASS)
                .pushReaction(PushReaction.DESTROY).speedFactor(0.9f);
    }

    private static DeferredBlock<Block> registerFarmland(String name, DeferredBlock<Block> soil, float growthSpeed, MapColor color) {
        return BLOCKS.registerBlock(name, props -> new GardenBedBlock(props, soil, growthSpeed),
                BlockBehaviour.Properties.of().mapColor(color).randomTicks().strength(0.6f).sound(SoundType.GRAVEL)
                        .isViewBlocking((state, level, pos) -> true).isSuffocating((state, level, pos) -> true)
                        .pushReaction(PushReaction.DESTROY));
    }

    private static BlockBehaviour.Properties cropProps() {
        return BlockBehaviour.Properties.of().mapColor(MapColor.PLANT).noCollission().randomTicks().instabreak()
                .sound(SoundType.CROP).pushReaction(PushReaction.DESTROY);
    }

    private static DeferredBlock<SupportBlock> registerSupport(String name, boolean beam, int horizontal, int loneHorizontal,
                                                               int vertical, BlockBehaviour.Properties properties) {
        return BLOCKS.registerBlock(name, props -> new SupportBlock(props, beam, horizontal, loneHorizontal, vertical), properties);
    }

    private static BlockBehaviour.Properties woodSupportProps() {
        return BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).strength(2.0f).sound(SoundType.WOOD).noOcclusion()
                .ignitedByLava().pushReaction(PushReaction.DESTROY);
    }

    private static BlockBehaviour.Properties ironSupportProps() {
        return BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(3.0f, 6.0f).sound(SoundType.METAL).noOcclusion()
                .pushReaction(PushReaction.DESTROY);
    }

    // === ПОГРЕБ: 5 материалов стен, вентиляция, дверь и полка ===
    public static final DeferredBlock<CellarEarthBlock> CELLAR_EARTH = BLOCKS.registerBlock("cellar_earth",
            CellarEarthBlock::new,
            BlockBehaviour.Properties.of().mapColor(MapColor.DIRT).strength(1.0f).sound(SoundType.GRAVEL));
    public static final DeferredBlock<Block> CELLAR_WALL_WOOD = BLOCKS.registerSimpleBlock("cellar_wall_wood",
            BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).strength(2.0f).sound(SoundType.WOOD));
    public static final DeferredBlock<Block> CELLAR_WALL_STONE = BLOCKS.registerSimpleBlock("cellar_wall_stone",
            BlockBehaviour.Properties.of().mapColor(MapColor.STONE).strength(3.0f, 9.0f).sound(SoundType.STONE).requiresCorrectToolForDrops());
    public static final DeferredBlock<Block> CELLAR_WALL_BRICK = BLOCKS.registerSimpleBlock("cellar_wall_brick",
            BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_RED).strength(2.5f, 8.0f).sound(SoundType.STONE).requiresCorrectToolForDrops());
    public static final DeferredBlock<Block> CELLAR_WALL_INSULATED = BLOCKS.registerSimpleBlock("cellar_wall_insulated",
            BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BROWN).strength(2.0f, 6.0f).sound(SoundType.WOOL));
    public static final DeferredBlock<Block> CELLAR_VENT = BLOCKS.registerSimpleBlock("cellar_vent",
            BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(2.5f).sound(SoundType.METAL).noOcclusion());
    public static final DeferredBlock<DoorBlock> CELLAR_DOOR = BLOCKS.registerBlock("cellar_door",
            props -> new DoorBlock(BlockSetType.OAK, props),
            BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).strength(2.0f).sound(SoundType.WOOD).noOcclusion());
    public static final DeferredBlock<Block> CELLAR_SHELF = BLOCKS.registerBlock("cellar_shelf",
            CellarShelfBlock::new, CellarShelfBlock.shelfProperties());

    private static DeferredBlock<Block> registerBackpack(String name, MapColor color) {
        return BLOCKS.registerBlock(name, BackpackBlock::new,
                BlockBehaviour.Properties.of().mapColor(color).strength(0.5f).sound(SoundType.WOOL).noOcclusion().pushReaction(PushReaction.DESTROY));
    }
}
