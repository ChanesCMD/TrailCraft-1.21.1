package io.github.ChanesCMD.trailcraft.init;

import io.github.ChanesCMD.trailcraft.smelting.FlintItem;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.DyeItem;
import net.minecraft.world.item.DiggerItem;
import net.minecraft.world.item.DoubleHighBlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemNameBlockItem;
import net.minecraft.world.item.ShearsItem;
import net.minecraft.world.item.Tiers;
import io.github.ChanesCMD.trailcraft.item.CellarFrameItem;
import io.github.ChanesCMD.trailcraft.item.SupportItem;
import io.github.ChanesCMD.trailcraft.item.SteigerHammerItem;
import io.github.ChanesCMD.trailcraft.item.GeologicalHammerItem;
import io.github.ChanesCMD.trailcraft.item.BackpackItem;
import io.github.ChanesCMD.trailcraft.item.PocketItem;
import io.github.ChanesCMD.trailcraft.item.WarmClothingItem;
import io.github.ChanesCMD.trailcraft.item.HeatClothingItem;
import io.github.ChanesCMD.trailcraft.item.BastShoesItem;
import io.github.ChanesCMD.trailcraft.item.CoinItem;
import io.github.ChanesCMD.trailcraft.item.ClaimWandItem;
import io.github.ChanesCMD.trailcraft.item.FlaskItem;
import io.github.ChanesCMD.trailcraft.item.WalletItem;
import io.github.ChanesCMD.trailcraft.item.BranchStickItem;
import io.github.ChanesCMD.trailcraft.item.ClothBlankItem;
import io.github.ChanesCMD.trailcraft.item.JuteBandageItem;
import io.github.ChanesCMD.trailcraft.item.PlantainLeafItem;
import io.github.ChanesCMD.trailcraft.item.FirestarterItem;
import io.github.ChanesCMD.trailcraft.item.HammerItem;
import io.github.ChanesCMD.trailcraft.item.PebbleItem;
import io.github.ChanesCMD.trailcraft.item.ThermometerItem;
import io.github.ChanesCMD.trailcraft.item.TurfCutterItem;
import io.github.ChanesCMD.trailcraft.item.WoollyHideItem;
import io.github.ChanesCMD.trailcraft.item.RawHideItem;
import io.github.ChanesCMD.trailcraft.farm.Farm;
import net.neoforged.neoforge.common.DeferredSpawnEggItem;
import net.neoforged.neoforge.registries.DeferredItem;
import io.github.ChanesCMD.trailcraft.animal.Species;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.List;
import net.neoforged.neoforge.registries.DeferredRegister;
import io.github.ChanesCMD.trailcraft.TrailCraft;

public class ModItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(TrailCraft.MODID);

    // === КАМНИ (12) ===
    public static final DeferredItem<BlockItem> ANDESITE = ITEMS.registerSimpleBlockItem("andesite", ModBlocks.ANDESITE);
    public static final DeferredItem<BlockItem> CHALK = ITEMS.registerSimpleBlockItem("chalk", ModBlocks.CHALK);
    public static final DeferredItem<BlockItem> DIORITE = ITEMS.registerSimpleBlockItem("diorite", ModBlocks.DIORITE);
    public static final DeferredItem<BlockItem> DOLOMITE = ITEMS.registerSimpleBlockItem("dolomite", ModBlocks.DOLOMITE);
    public static final DeferredItem<BlockItem> GABBRO = ITEMS.registerSimpleBlockItem("gabbro", ModBlocks.GABBRO);
    public static final DeferredItem<BlockItem> GRANITE = ITEMS.registerSimpleBlockItem("granite", ModBlocks.GRANITE);
    public static final DeferredItem<BlockItem> GRAY_GRANITE = ITEMS.registerSimpleBlockItem("gray_granite", ModBlocks.GRAY_GRANITE);
    public static final DeferredItem<BlockItem> MARBLE = ITEMS.registerSimpleBlockItem("marble", ModBlocks.MARBLE);
    public static final DeferredItem<BlockItem> SANDSTONE = ITEMS.registerSimpleBlockItem("sandstone", ModBlocks.SANDSTONE);
    public static final DeferredItem<BlockItem> SHALE = ITEMS.registerSimpleBlockItem("shale", ModBlocks.SHALE);

    // === БАЗОВЫЕ БЛОКИ (9) ===
    public static final DeferredItem<BlockItem> ZHELTOZEM = ITEMS.registerSimpleBlockItem("zheltozem", ModBlocks.ZHELTOZEM);
    public static final DeferredItem<BlockItem> BUROZEM = ITEMS.registerSimpleBlockItem("burozem", ModBlocks.BUROZEM);
    public static final DeferredItem<BlockItem> CHERNOZEM = ITEMS.registerSimpleBlockItem("chernozem", ModBlocks.CHERNOZEM);
    public static final DeferredItem<BlockItem> LOAM = ITEMS.registerSimpleBlockItem("loam", ModBlocks.LOAM);
    public static final DeferredItem<BlockItem> CLAY_WHITE = ITEMS.registerSimpleBlockItem("clay_white", ModBlocks.CLAY_WHITE);
    public static final DeferredItem<BlockItem> CLAY_BLUE = ITEMS.registerSimpleBlockItem("clay_blue", ModBlocks.CLAY_BLUE);
    public static final DeferredItem<BlockItem> CLAY_RED = ITEMS.registerSimpleBlockItem("clay_red", ModBlocks.CLAY_RED);
    public static final DeferredItem<BlockItem> CLAY_GRAY = ITEMS.registerSimpleBlockItem("clay_gray", ModBlocks.CLAY_GRAY);
    public static final DeferredItem<BlockItem> PEAT = ITEMS.registerSimpleBlockItem("peat", ModBlocks.PEAT);

    // === ТРАВЯНЫЕ ПАРЫ (9) ===
    public static final DeferredItem<BlockItem> ZHELTOZEM_GRASS = ITEMS.registerSimpleBlockItem("zheltozem_grass", ModBlocks.ZHELTOZEM_GRASS);
    public static final DeferredItem<BlockItem> BUROZEM_GRASS = ITEMS.registerSimpleBlockItem("burozem_grass", ModBlocks.BUROZEM_GRASS);
    public static final DeferredItem<BlockItem> CHERNOZEM_GRASS = ITEMS.registerSimpleBlockItem("chernozem_grass", ModBlocks.CHERNOZEM_GRASS);
    public static final DeferredItem<BlockItem> LOAM_GRASS = ITEMS.registerSimpleBlockItem("loam_grass", ModBlocks.LOAM_GRASS);
    public static final DeferredItem<BlockItem> CLAY_WHITE_GRASS = ITEMS.registerSimpleBlockItem("clay_white_grass", ModBlocks.CLAY_WHITE_GRASS);
    public static final DeferredItem<BlockItem> CLAY_BLUE_GRASS = ITEMS.registerSimpleBlockItem("clay_blue_grass", ModBlocks.CLAY_BLUE_GRASS);
    public static final DeferredItem<BlockItem> CLAY_RED_GRASS = ITEMS.registerSimpleBlockItem("clay_red_grass", ModBlocks.CLAY_RED_GRASS);
    public static final DeferredItem<BlockItem> CLAY_GRAY_GRASS = ITEMS.registerSimpleBlockItem("clay_gray_grass", ModBlocks.CLAY_GRAY_GRASS);
    public static final DeferredItem<BlockItem> PEAT_GRASS = ITEMS.registerSimpleBlockItem("peat_grass", ModBlocks.PEAT_GRASS);

    // === ГРЯДКИ (3): в выживании вспахиваются тяпкой из почвы или дёрна ===
    public static final DeferredItem<BlockItem> ZHELTOZEM_FARMLAND = ITEMS.registerSimpleBlockItem("zheltozem_farmland", ModBlocks.ZHELTOZEM_FARMLAND);
    public static final DeferredItem<BlockItem> BUROZEM_FARMLAND = ITEMS.registerSimpleBlockItem("burozem_farmland", ModBlocks.BUROZEM_FARMLAND);
    public static final DeferredItem<BlockItem> CHERNOZEM_FARMLAND = ITEMS.registerSimpleBlockItem("chernozem_farmland", ModBlocks.CHERNOZEM_FARMLAND);

    // === ПЕСОК (4) ===
    public static final DeferredItem<BlockItem> SAND_WHITE = ITEMS.registerSimpleBlockItem("sand_white", ModBlocks.SAND_WHITE);
    public static final DeferredItem<BlockItem> SAND_YELLOW = ITEMS.registerSimpleBlockItem("sand_yellow", ModBlocks.SAND_YELLOW);
    public static final DeferredItem<BlockItem> SAND_GRAY = ITEMS.registerSimpleBlockItem("sand_gray", ModBlocks.SAND_GRAY);
    public static final DeferredItem<BlockItem> SAND_RED = ITEMS.registerSimpleBlockItem("sand_red", ModBlocks.SAND_RED);

    // === ИЛ (1) ===
    public static final DeferredItem<BlockItem> SILT = ITEMS.registerSimpleBlockItem("silt", ModBlocks.SILT);

    // === ТРАВА (3) ===
    public static final DeferredItem<BlockItem> GRASS_MEDIUM = ITEMS.registerSimpleBlockItem("grass_medium", ModBlocks.GRASS_MEDIUM);
    public static final DeferredItem<BlockItem> GRASS_SMALL = ITEMS.registerSimpleBlockItem("grass_small", ModBlocks.GRASS_SMALL);
    public static final DeferredItem<BlockItem> GRASS_TALL = ITEMS.registerSimpleBlockItem("grass_tall", ModBlocks.GRASS_TALL);
    public static final DeferredItem<BlockItem> HIGH_DENSE_GRASS = ITEMS.registerSimpleBlockItem("high_dense_grass", ModBlocks.HIGH_DENSE_GRASS);

    // === ДИКИЕ РАСТЕНИЯ (в выживании растут сами: с кустов падают ветки, с моркови и картофеля — морковь и картофель) ===
    public static final DeferredItem<BlockItem> CURRANT_BUSH = ITEMS.registerSimpleBlockItem("currant_bush", ModBlocks.CURRANT_BUSH);
    public static final DeferredItem<BlockItem> CLOUDBERRY_BUSH = ITEMS.registerSimpleBlockItem("cloudberry_bush", ModBlocks.CLOUDBERRY_BUSH);
    public static final DeferredItem<BlockItem> GOOSEBERRY_BUSH = ITEMS.registerSimpleBlockItem("gooseberry_bush", ModBlocks.GOOSEBERRY_BUSH);
    public static final DeferredItem<BlockItem> BLACKBERRY_BUSH = ITEMS.registerSimpleBlockItem("blackberry_bush", ModBlocks.BLACKBERRY_BUSH);
    public static final DeferredItem<BlockItem> WILD_CARROT = ITEMS.registerSimpleBlockItem("wild_carrot", ModBlocks.WILD_CARROT);
    public static final DeferredItem<BlockItem> WILD_POTATO = ITEMS.registerSimpleBlockItem("wild_potato", ModBlocks.WILD_POTATO);
    public static final DeferredItem<DoubleHighBlockItem> WILD_JUTE = ITEMS.registerItem("wild_jute",
            props -> new DoubleHighBlockItem(ModBlocks.WILD_JUTE.get(), props));
    public static final DeferredItem<DoubleHighBlockItem> DENSE_GRASS = ITEMS.registerItem("dense_grass",
            props -> new DoubleHighBlockItem(ModBlocks.DENSE_GRASS.get(), props));

    // === НОВЫЕ ДИКИЕ РАСТЕНИЯ ===
    public static final DeferredItem<BlockItem> MILLET = ITEMS.registerSimpleBlockItem("millet", ModBlocks.MILLET);
    public static final DeferredItem<BlockItem> NETTLE = ITEMS.registerSimpleBlockItem("nettle", ModBlocks.NETTLE);
    public static final DeferredItem<BlockItem> PLANTAIN = ITEMS.registerSimpleBlockItem("plantain", ModBlocks.PLANTAIN);
    public static final DeferredItem<BlockItem> WORMWOOD = ITEMS.registerSimpleBlockItem("wormwood", ModBlocks.WORMWOOD);
    public static final DeferredItem<BlockItem> COLUMBINE = ITEMS.registerSimpleBlockItem("columbine", ModBlocks.COLUMBINE);
    public static final DeferredItem<DoubleHighBlockItem> CATTAIL = ITEMS.registerItem("cattail",
            props -> new DoubleHighBlockItem(ModBlocks.CATTAIL.get(), props));

    // === СОРНЯКИ ИЗ АРХИВА ===
    public static final DeferredItem<BlockItem> QUACKGRASS = ITEMS.registerSimpleBlockItem("quackgrass", ModBlocks.QUACKGRASS);
    public static final DeferredItem<BlockItem> ANNUAL_BLUEGRASS = ITEMS.registerSimpleBlockItem("annual_bluegrass", ModBlocks.ANNUAL_BLUEGRASS);
    public static final DeferredItem<BlockItem> COLTSFOOT = ITEMS.registerSimpleBlockItem("coltsfoot", ModBlocks.COLTSFOOT);
    public static final DeferredItem<BlockItem> RAGWEED = ITEMS.registerSimpleBlockItem("ragweed", ModBlocks.RAGWEED);
    public static final DeferredItem<BlockItem> MUGWORT = ITEMS.registerSimpleBlockItem("mugwort", ModBlocks.MUGWORT);
    public static final DeferredItem<BlockItem> AMARANTH = ITEMS.registerSimpleBlockItem("amaranth", ModBlocks.AMARANTH);
    public static final DeferredItem<BlockItem> HORSEWEED = ITEMS.registerSimpleBlockItem("horseweed", ModBlocks.HORSEWEED);
    public static final DeferredItem<BlockItem> SANDBUR = ITEMS.registerSimpleBlockItem("sandbur", ModBlocks.SANDBUR);
    public static final DeferredItem<BlockItem> PUNCTUREVINE = ITEMS.registerSimpleBlockItem("puncturevine", ModBlocks.PUNCTUREVINE);
    public static final DeferredItem<BlockItem> YARROW = ITEMS.registerSimpleBlockItem("yarrow", ModBlocks.YARROW);
    public static final DeferredItem<BlockItem> CHICKWEED = ITEMS.registerSimpleBlockItem("chickweed", ModBlocks.CHICKWEED);
    public static final DeferredItem<BlockItem> PEARLWORT = ITEMS.registerSimpleBlockItem("pearlwort", ModBlocks.PEARLWORT);
    public static final DeferredItem<BlockItem> SPURGE = ITEMS.registerSimpleBlockItem("spurge", ModBlocks.SPURGE);
    public static final DeferredItem<BlockItem> HYDRALLA = ITEMS.registerSimpleBlockItem("hydrilla", ModBlocks.HYDRALLA);

    public static final DeferredItem<BlockItem> STONE_ANVIL = ITEMS.registerSimpleBlockItem("stone_anvil", ModBlocks.STONE_ANVIL);

    // === ЯГОДЫ (еда, Farm.BERRY_FOOD) ===
    public static final DeferredItem<Item> CURRANT = ITEMS.registerItem("currant", props -> new Item(props.food(Farm.BERRY_FOOD)));
    public static final DeferredItem<Item> CLOUDBERRY = ITEMS.registerItem("cloudberry", props -> new Item(props.food(Farm.BERRY_FOOD)));
    public static final DeferredItem<Item> GOOSEBERRY = ITEMS.registerItem("gooseberry", props -> new Item(props.food(Farm.BERRY_FOOD)));
    public static final DeferredItem<Item> BLACKBERRY = ITEMS.registerItem("blackberry", props -> new Item(props.food(Farm.BERRY_FOOD)));

    // === ДЖУТ ===
    /** Волокно джута: из трёх — верёвка. */
    public static final DeferredItem<Item> JUTE = ITEMS.registerSimpleItem("jute");
    /** Семена джута: сажаются только на грядку (блок jute_crop). */
    public static final DeferredItem<ItemNameBlockItem> JUTE_SEEDS = ITEMS.registerItem("jute_seeds",
            props -> new ItemNameBlockItem(ModBlocks.JUTE_CROP.get(), props));
    public static final DeferredItem<Item> ROPE = ITEMS.registerSimpleItem("rope");
    /** Тканевая заготовка: 3 джута и обработанная палка; с палкой в другой руке ПКМ — тканевое полотно. */
    public static final DeferredItem<ClothBlankItem> CLOTH_BLANK = ITEMS.registerItem("cloth_blank", ClothBlankItem::new);
    /** Тканевое полотно: 3 полотна и верёвка — армейский вещмешок. */
    public static final DeferredItem<Item> CLOTH = ITEMS.registerSimpleItem("cloth");
    public static final DeferredItem<Item> JUTE_BANDAGE = ITEMS.registerItem("jute_bandage", JuteBandageItem::new);
    public static final DeferredItem<Item> PLANTAIN_LEAF = ITEMS.registerItem("plantain_leaf", PlantainLeafItem::new);
    public static final DeferredItem<DeferredSpawnEggItem> CAPERCAILLIE_SPAWN_EGG = ITEMS.registerItem("capercaillie_spawn_egg",
            props -> new DeferredSpawnEggItem(ModEntities.CAPERCAILLIE, 0x2F3034, 0x3E6F5F, props));

    // === ПРЕДМЕТЫ ===
    public static final DeferredItem<Item> CLAY_BALL_WHITE = ITEMS.registerSimpleItem("clay_ball_white");
    public static final DeferredItem<Item> CLAY_BALL_BLUE = ITEMS.registerSimpleItem("clay_ball_blue");
    public static final DeferredItem<Item> CLAY_BALL_GRAY = ITEMS.registerSimpleItem("clay_ball_gray");
    public static final DeferredItem<Item> CLAY_BALL_RED = ITEMS.registerSimpleItem("clay_ball_red");

    // === ГРАВИЙ (12) ===
    public static final DeferredItem<BlockItem> ANDESITE_GRAVEL = ITEMS.registerSimpleBlockItem("andesite_gravel", ModBlocks.ANDESITE_GRAVEL);
    public static final DeferredItem<BlockItem> BASALT_GRAVEL = ITEMS.registerSimpleBlockItem("basalt_gravel", ModBlocks.BASALT_GRAVEL);
    public static final DeferredItem<BlockItem> CHALK_GRAVEL = ITEMS.registerSimpleBlockItem("chalk_gravel", ModBlocks.CHALK_GRAVEL);
    public static final DeferredItem<BlockItem> DIORITE_GRAVEL = ITEMS.registerSimpleBlockItem("diorite_gravel", ModBlocks.DIORITE_GRAVEL);
    public static final DeferredItem<BlockItem> DOLOMITE_GRAVEL = ITEMS.registerSimpleBlockItem("dolomite_gravel", ModBlocks.DOLOMITE_GRAVEL);
    public static final DeferredItem<BlockItem> GABBRO_GRAVEL = ITEMS.registerSimpleBlockItem("gabbro_gravel", ModBlocks.GABBRO_GRAVEL);
    public static final DeferredItem<BlockItem> GRANITE_GRAVEL = ITEMS.registerSimpleBlockItem("granite_gravel", ModBlocks.GRANITE_GRAVEL);
    public static final DeferredItem<BlockItem> GRAY_GRANITE_GRAVEL = ITEMS.registerSimpleBlockItem("gray_granite_gravel", ModBlocks.GRAY_GRANITE_GRAVEL);
    public static final DeferredItem<BlockItem> LIMESTONE_GRAVEL = ITEMS.registerSimpleBlockItem("limestone_gravel", ModBlocks.LIMESTONE_GRAVEL);
    public static final DeferredItem<BlockItem> MARBLE_GRAVEL = ITEMS.registerSimpleBlockItem("marble_gravel", ModBlocks.MARBLE_GRAVEL);
    public static final DeferredItem<BlockItem> SANDSTONE_GRAVEL = ITEMS.registerSimpleBlockItem("sandstone_gravel", ModBlocks.SANDSTONE_GRAVEL);
    public static final DeferredItem<BlockItem> SHALE_GRAVEL = ITEMS.registerSimpleBlockItem("shale_gravel", ModBlocks.SHALE_GRAVEL);

    // === БУЛЫЖНИК ИЗ ПОРОД ===
    static {
        ModBlocks.COBBLESTONES.values().forEach(ITEMS::registerSimpleBlockItem);
        ModBlocks.SLABS.values().forEach(ITEMS::registerSimpleBlockItem);
    }

    // Дёрнорез: добывает блоки вместе с дёрном
    public static final DeferredItem<TurfCutterItem> TURF_CUTTER = ITEMS.registerItem("turf_cutter",
            props -> new TurfCutterItem(Tiers.IRON, props.attributes(DiggerItem.createAttributes(Tiers.IRON, 1.0F, -2.8F))));

    // Остальные инструменты (кирки, топоры, ножи, копья и т. д.) — в ModTools

    // === КАМЕШКИ (12) ===
    public static final DeferredItem<PebbleItem> ANDESITE_PEBBLE = ITEMS.registerItem("andesite_pebble",
            props -> new PebbleItem(ModBlocks.ANDESITE_PEBBLE.get(), props));
    public static final DeferredItem<PebbleItem> BASALT_PEBBLE = ITEMS.registerItem("basalt_pebble",
            props -> new PebbleItem(ModBlocks.BASALT_PEBBLE.get(), props));
    public static final DeferredItem<PebbleItem> CHALK_PEBBLE = ITEMS.registerItem("chalk_pebble",
            props -> new PebbleItem(ModBlocks.CHALK_PEBBLE.get(), props));
    public static final DeferredItem<PebbleItem> DIORITE_PEBBLE = ITEMS.registerItem("diorite_pebble",
            props -> new PebbleItem(ModBlocks.DIORITE_PEBBLE.get(), props));
    public static final DeferredItem<PebbleItem> DOLOMITE_PEBBLE = ITEMS.registerItem("dolomite_pebble",
            props -> new PebbleItem(ModBlocks.DOLOMITE_PEBBLE.get(), props));
    public static final DeferredItem<PebbleItem> GABBRO_PEBBLE = ITEMS.registerItem("gabbro_pebble",
            props -> new PebbleItem(ModBlocks.GABBRO_PEBBLE.get(), props));
    public static final DeferredItem<PebbleItem> GRANITE_PEBBLE = ITEMS.registerItem("granite_pebble",
            props -> new PebbleItem(ModBlocks.GRANITE_PEBBLE.get(), props));
    public static final DeferredItem<PebbleItem> GRAY_GRANITE_PEBBLE = ITEMS.registerItem("gray_granite_pebble",
            props -> new PebbleItem(ModBlocks.GRAY_GRANITE_PEBBLE.get(), props));
    public static final DeferredItem<PebbleItem> LIMESTONE_PEBBLE = ITEMS.registerItem("limestone_pebble",
            props -> new PebbleItem(ModBlocks.LIMESTONE_PEBBLE.get(), props));
    public static final DeferredItem<PebbleItem> MARBLE_PEBBLE = ITEMS.registerItem("marble_pebble",
            props -> new PebbleItem(ModBlocks.MARBLE_PEBBLE.get(), props));
    public static final DeferredItem<PebbleItem> SANDSTONE_PEBBLE = ITEMS.registerItem("sandstone_pebble",
            props -> new PebbleItem(ModBlocks.SANDSTONE_PEBBLE.get(), props));
    public static final DeferredItem<PebbleItem> SHALE_PEBBLE = ITEMS.registerItem("shale_pebble",
            props -> new PebbleItem(ModBlocks.SHALE_PEBBLE.get(), props));

    // === ПАЛКИ ===
    /** Обычная ветка: 3 раза ПКМ по породе, и получается обработанная палка; кладётся на землю (блок fallen_branch). */
    public static final DeferredItem<BranchStickItem> STICK_BRANCH = ITEMS.registerItem("stick_branch",
            props -> new BranchStickItem(ModBlocks.FALLEN_BRANCH.get(), props));
    public static final DeferredItem<Item> STICK_PROCESSED = ITEMS.registerSimpleItem("stick_processed");
    /** Жезл выделения приватов и комнат (золотая палка-инструмент). */
    public static final DeferredItem<ClaimWandItem> CLAIM_WAND = ITEMS.registerItem("claim_wand",
            props -> new ClaimWandItem(props.stacksTo(1)));
    /** Обработанная палка, пропитанная креозотом (наливатель Create, scripts/gen_fluids.py) — для лука. */
    public static final DeferredItem<Item> STICK_IMPREGNATED = ITEMS.registerSimpleItem("stick_impregnated");
    /** Древесный уголь из жёрнова — для креозота. */
    public static final DeferredItem<Item> CHARCOAL_DUST = ITEMS.registerSimpleItem("charcoal_dust");
    /** Кора из жёрнова; с водой в смесителе — заготовка бумаги, её прессуют в бумагу. */
    public static final DeferredItem<Item> SAWDUST = ITEMS.registerSimpleItem("sawdust");
    public static final DeferredItem<Item> PAPER_BLANK = ITEMS.registerSimpleItem("paper_blank");
    /** Длинная палка: две обработанные палки по диагонали; древко копий. */
    public static final DeferredItem<Item> LONG_STICK = ITEMS.registerSimpleItem("long_stick");
    /** Огниво: складывает костёр из выброшенных тонких брёвен (1–4) и 4 веток и разжигает его (FirestarterItem). */
    public static final DeferredItem<FirestarterItem> FIRESTARTER = ITEMS.registerItem("firestarter",
            props -> new FirestarterItem(props.durability(FirestarterItem.DURABILITY)));
    /** Каменный молоток: твёрдый камешек на обработанной палке, дробит самородки в шихту (HammerItem). */
    public static final DeferredItem<HammerItem> STONE_HAMMER = ITEMS.registerItem("stone_hammer",
            props -> new HammerItem(props.durability(HammerItem.DURABILITY)));
    /** Медный, бронзовый, железный и стальной молотки: ими дробят куски руды в чистую шихту (HammerItem). */
    public static final Map<String, DeferredItem<HammerItem>> HAMMERS = new LinkedHashMap<>();

    static {
        for (String[] hammer : new String[][]{{"copper", "190"}, {"bronze", "220"}, {"iron", "250"}, {"steel", "700"}}) {
            HAMMERS.put(hammer[0], ITEMS.registerItem(hammer[0] + "_hammer",
                    props -> new HammerItem(props.durability(Integer.parseInt(hammer[1])))));
        }
    }

    // === ПЕНЬ ДЛЯ РУБКИ ===
    public static final DeferredItem<BlockItem> CHOPPING_STUMP = ITEMS.registerSimpleBlockItem("chopping_stump", ModBlocks.CHOPPING_STUMP);

    // === ШКУРА И КОЖА, ЯЙЦО, ЯБЛОКО (scripts/gen_animal_goods.py) ===
    /** Сырая шкура: падает с животных вместо ванильной кожи (loot/ReplaceItemModifier); с ножом — мини-игра оскобления. */
    public static final DeferredItem<RawHideItem> RAW_HIDE = ITEMS.registerItem("raw_hide", RawHideItem::new);
    /** Шерстяная шкура овцы и козы: ножницами или ножом с неё срезают шерсть, остаётся сырая шкура (item/WoollyHideItem). */
    public static final DeferredItem<WoollyHideItem> WOOLLY_HIDE = ITEMS.registerItem("woolly_hide", WoollyHideItem::new);
    /** Выскобленная шкура: с 2 корами (дубление) — кожа. */
    public static final DeferredItem<Item> SCRAPED_HIDE = ITEMS.registerSimpleItem("scraped_hide");
    /** Своя кожа (c:leathers вместо ванильной). */
    public static final DeferredItem<Item> LEATHER = ITEMS.registerSimpleItem("leather");
    /** Мелкая сырая шкура: падает с кроликов вместо их шкурки и с лис/фенеков; с ножом — мини-игра оскобления. */
    public static final DeferredItem<RawHideItem> SMALL_RAW_HIDE = ITEMS.registerItem("small_raw_hide", RawHideItem::new);
    /** Мелкая выскобленная шкура: ножом, дубится в бочке до мелкой кожи. */
    public static final DeferredItem<Item> SMALL_SCRAPED_HIDE = ITEMS.registerSimpleItem("small_scraped_hide");
    /** Мелкая кожа: результат дубления мелкой шкуры. */
    public static final DeferredItem<Item> SMALL_LEATHER = ITEMS.registerSimpleItem("small_leather");
    /** Шерсть: стрижка живой овцы и шерстяная шкура (ножницы); 4 шерсти — блок шерсти. */
    public static final DeferredItem<Item> WOOL = ITEMS.registerSimpleItem("wool");
    /** Мех пушного зверя (лиса, песец, волк, бобёр, заяц): шапка, рукавицы, подкладка; не дубится. */
    public static final DeferredItem<Item> FUR = ITEMS.registerSimpleItem("fur");
    /** Жир: свечи (с нитью), позже — пропитка кожи и жарка. */
    public static final DeferredItem<Item> FAT = ITEMS.registerSimpleItem("fat");
    /** Сухожилие: 2 нити, позже — тетива и клей. */
    public static final DeferredItem<Item> SINEW = ITEMS.registerSimpleItem("sinew");
    /** Кишки: струна, позже — оболочка колбас. */
    public static final DeferredItem<Item> GUTS = ITEMS.registerSimpleItem("guts");
    /** Куриное яйцо: курица несёт его вместо ванильного (TrailBird), c:eggs. */
    public static final DeferredItem<Item> EGG = ITEMS.registerSimpleItem("egg");
    /** Плоды фруктовых деревьев на амадзу (ModWood.FRUIT_TREES): падают с их листвы (scripts/gen_fruit_trees.py). */
    public static final DeferredItem<Item> PEAR = ITEMS.registerItem("pear",
            props -> new Item(props.food(new FoodProperties.Builder().nutrition(4).saturationModifier(0.3f).build())));
    public static final DeferredItem<Item> PLUM = ITEMS.registerItem("plum",
            props -> new Item(props.food(new FoodProperties.Builder().nutrition(3).saturationModifier(0.3f).build())));
    public static final DeferredItem<Item> CHERRY = ITEMS.registerItem("cherry",
            props -> new Item(props.food(new FoodProperties.Builder().nutrition(2).saturationModifier(0.2f).fast().build())));
    public static final DeferredItem<Item> APRICOT = ITEMS.registerItem("apricot",
            props -> new Item(props.food(new FoodProperties.Builder().nutrition(3).saturationModifier(0.3f).build())));

    // === СВОИ РАСТЕНИЯ (scripts/gen_plants.py) ===
    public static final DeferredItem<BlockItem> SEAWEED = ITEMS.registerSimpleBlockItem("seaweed", ModBlocks.SEAWEED);
    public static final DeferredItem<BlockItem> TALL_SEAWEED = ITEMS.registerSimpleBlockItem("tall_seaweed", ModBlocks.TALL_SEAWEED);
    /** Сушёная водоросль (костёр): съедобна, как ванильная сушёная ламинария; ремни, воронки, туннели Create. */
    public static final DeferredItem<Item> DRIED_SEAWEED = ITEMS.registerItem("dried_seaweed",
            props -> new Item(props.food(new FoodProperties.Builder().nutrition(1).saturationModifier(0.3f).fast().build())));
    public static final DeferredItem<BlockItem> DRIED_SEAWEED_BLOCK = ITEMS.registerSimpleBlockItem("dried_seaweed_block", ModBlocks.DRIED_SEAWEED_BLOCK);
    public static final DeferredItem<BlockItem> TORCH = ITEMS.registerItem("torch",
            props -> new net.minecraft.world.item.StandingAndWallBlockItem(ModBlocks.TORCH.get(),
                    ModBlocks.WALL_TORCH.get(), props, net.minecraft.core.Direction.DOWN));

    public static final DeferredItem<BlockItem> ROOTED_ZELTOZEM = ITEMS.registerSimpleBlockItem("rooted_zheltozem", ModBlocks.ROOTED_ZELTOZEM);
    public static final DeferredItem<BlockItem> ROOTED_BUROZEM = ITEMS.registerSimpleBlockItem("rooted_burozem", ModBlocks.ROOTED_BUROZEM);
    public static final DeferredItem<BlockItem> ROOTED_CHERNOZEM = ITEMS.registerSimpleBlockItem("rooted_chernozem", ModBlocks.ROOTED_CHERNOZEM);
    public static final DeferredItem<BlockItem> CACTUS = ITEMS.registerSimpleBlockItem("cactus", ModBlocks.CACTUS);
    /** Зелёный краситель — кактус на костре; с мукой и водой в смесителе Create — слизь. */
    public static final DeferredItem<Item> WHEAT = ITEMS.registerSimpleItem("wheat");
    public static final DeferredItem<ItemNameBlockItem> WHEAT_SEEDS = ITEMS.registerItem("wheat_seeds",
            props -> new ItemNameBlockItem(ModBlocks.WHEAT.get(), props));
    public static final DeferredItem<BlockItem> SUGAR_CANE = ITEMS.registerSimpleBlockItem("sugar_cane", ModBlocks.SUGAR_CANE);
    public static final DeferredItem<Item> SUGAR_BEET = ITEMS.registerItem("sugar_beet",
            props -> new Item(props.food(new FoodProperties.Builder().nutrition(1).saturationModifier(0.6f).build())));
    public static final DeferredItem<ItemNameBlockItem> SUGAR_BEET_SEEDS = ITEMS.registerItem("sugar_beet_seeds",
            props -> new ItemNameBlockItem(ModBlocks.SUGAR_BEET.get(), props));
    public static final DeferredItem<ItemNameBlockItem> COCOA_BEANS = ITEMS.registerItem("cocoa_beans",
            props -> new ItemNameBlockItem(ModBlocks.COCOA.get(), props));

    // === БЛОК СОЛОМЫ И КРОВАТЬ ИЗ СОЛОМЫ ===
    public static final DeferredItem<BlockItem> BITUMINOUS_COAL_BLOCK = ITEMS.registerSimpleBlockItem("bituminous_coal_block", ModBlocks.BITUMINOUS_COAL_BLOCK);
    public static final DeferredItem<BlockItem> COAL_BURNER = ITEMS.registerSimpleBlockItem("coal_burner", ModBlocks.COAL_BURNER);
    public static final DeferredItem<BlockItem> REINFORCED_FLUID_PIPE = ITEMS.registerSimpleBlockItem("reinforced_fluid_pipe", ModBlocks.REINFORCED_FLUID_PIPE);
    /** Заготовка прочного листа — промежуточный предмет последовательной сборки Create. */
    public static final DeferredItem<com.simibubi.create.content.processing.sequenced.SequencedAssemblyItem> INCOMPLETE_STURDY_SHEET =
            ITEMS.registerItem("incomplete_sturdy_sheet", com.simibubi.create.content.processing.sequenced.SequencedAssemblyItem::new);
    /** Порошок гематита (дробильные колёса из дроблёного рудного железа) — для прочного листа. */
    public static final DeferredItem<Item> HEMATITE_POWDER = ITEMS.registerSimpleItem("hematite_powder");
    public static final DeferredItem<BlockItem> WATER_BARREL = ITEMS.registerSimpleBlockItem("water_barrel", ModBlocks.WATER_BARREL);
    public static final DeferredItem<BlockItem> STRAW_BLOCK = ITEMS.registerSimpleBlockItem("straw_block", ModBlocks.STRAW_BLOCK);
    public static final DeferredItem<BlockItem> CHARCOAL_LAYER = ITEMS.registerSimpleBlockItem("charcoal_layer", ModBlocks.CHARCOAL_LAYER);
    public static final DeferredItem<BlockItem> STRAW_BED = ITEMS.registerSimpleBlockItem("straw_bed", ModBlocks.STRAW_BED);
    public static final DeferredItem<BlockItem> CELLAR_WALL_EARTH = ITEMS.registerSimpleBlockItem("cellar_wall_earth", ModBlocks.CELLAR_WALL_EARTH);
    public static final DeferredItem<BlockItem> CELLAR_WALL_WOOD = ITEMS.registerSimpleBlockItem("cellar_wall_wood", ModBlocks.CELLAR_WALL_WOOD);
    public static final DeferredItem<BlockItem> CELLAR_WALL_STONE = ITEMS.registerSimpleBlockItem("cellar_wall_stone", ModBlocks.CELLAR_WALL_STONE);
    public static final DeferredItem<BlockItem> CELLAR_WALL_BRICK = ITEMS.registerSimpleBlockItem("cellar_wall_brick", ModBlocks.CELLAR_WALL_BRICK);
    public static final DeferredItem<BlockItem> CELLAR_WALL_INSULATED = ITEMS.registerSimpleBlockItem("cellar_wall_insulated", ModBlocks.CELLAR_WALL_INSULATED);
    public static final DeferredItem<BlockItem> CELLAR_VENT = ITEMS.registerSimpleBlockItem("cellar_vent", ModBlocks.CELLAR_VENT);
    public static final DeferredItem<DoubleHighBlockItem> CELLAR_DOOR = ITEMS.registerItem("cellar_door",
            props -> new DoubleHighBlockItem(ModBlocks.CELLAR_DOOR.get(), props));
    public static final DeferredItem<BlockItem> CELLAR_SHELF = ITEMS.registerSimpleBlockItem("cellar_shelf", ModBlocks.CELLAR_SHELF);
    /** Обрешётка подвала: ПКМ по почве делает из неё землю в обрешётке. */
    public static final DeferredItem<CellarFrameItem> CELLAR_FRAME = ITEMS.registerItem("cellar_frame", CellarFrameItem::new);

    // === ОПОРЫ ===
    /** Опора: стойка столбом до 3 блоков, а по боку другой опоры — перекладина (SupportItem). */
    public static final DeferredItem<SupportItem> WOODEN_SUPPORT = ITEMS.registerItem("wooden_support",
            props -> new SupportItem(ModBlocks.WOODEN_SUPPORT.get(), ModBlocks.WOODEN_SUPPORT_BEAM.get(), props));
    public static final DeferredItem<SupportItem> IRON_SUPPORT = ITEMS.registerItem("iron_support",
            props -> new SupportItem(ModBlocks.IRON_SUPPORT.get(), ModBlocks.IRON_SUPPORT_BEAM.get(), props));
    /** Молоток штейгера: в руке показывает, что обвалится и что держат опоры (SteigerHammerItem). */
    public static final DeferredItem<SteigerHammerItem> STEIGER_HAMMER = ITEMS.registerItem("steiger_hammer",
            props -> new SteigerHammerItem(props.stacksTo(1)));
    /** Геологический молоток: ПКМ по блоку — что за руда вокруг (GeologicalHammerItem); медь, железо, сталь. */
    public static final DeferredItem<GeologicalHammerItem> GEOLOGICAL_HAMMER = ITEMS.registerItem("geological_hammer",
            props -> new GeologicalHammerItem(props.durability(GeologicalHammerItem.Tier.COPPER.durability),
                    GeologicalHammerItem.Tier.COPPER));
    /** Железный геологический молоток: все руды в радиусе 14 и куда копать. */
    public static final DeferredItem<GeologicalHammerItem> IRON_GEOLOGICAL_HAMMER = ITEMS.registerItem("iron_geological_hammer",
            props -> new GeologicalHammerItem(props.durability(GeologicalHammerItem.Tier.IRON.durability),
                    GeologicalHammerItem.Tier.IRON));
    /** Стальной геологический молоток: список руд и метки-иконки на блоках (OreHighlightPayload). */
    public static final DeferredItem<GeologicalHammerItem> STEEL_GEOLOGICAL_HAMMER = ITEMS.registerItem("steel_geological_hammer",
            props -> new GeologicalHammerItem(props.durability(GeologicalHammerItem.Tier.STEEL.durability),
                    GeologicalHammerItem.Tier.STEEL));

    // === КОСТЁР ===
    /** Костёр для креатива и JEI; в выживании его складывают огнивом. */
    public static final DeferredItem<BlockItem> CAMPFIRE = ITEMS.registerSimpleBlockItem("campfire", ModBlocks.CAMPFIRE);
    /** Зола: собирается с потухшего костра лопатой или кремнёвой мотыгой. */
    public static final DeferredItem<Item> ASH = ITEMS.registerSimpleItem("ash");
    /** Кора: падает при окорке бревна топором; 2 коры с водой в смесителе Create — бумага. */
    public static final DeferredItem<Item> BARK = ITEMS.registerSimpleItem("bark");
    /** Смола: с шансом при окорке хвойных (StrippableLogBlock); из неё клей Create. */
    public static final DeferredItem<Item> RESIN = ITEMS.registerSimpleItem("resin");
    /** Джутовая нить (в c:strings): 1 джут — 2 нити. */
    public static final DeferredItem<Item> JUTE_THREAD = ITEMS.registerSimpleItem("jute_thread");

    // === РЮКЗАКИ ===
    /** Тир 1 — армейский вещмешок, тир 2 — кожаный рюкзак, тир 3 — большой тактический. Отличаются числом карманов. */
    public static final DeferredItem<BackpackItem> DUFFEL_BACKPACK = ITEMS.registerItem("duffel_backpack",
            props -> new BackpackItem(ModBlocks.DUFFEL_BACKPACK.get(), props.stacksTo(1), BackpackItem.DUFFEL_POCKETS));
    public static final DeferredItem<BackpackItem> LEATHER_BACKPACK = ITEMS.registerItem("leather_backpack",
            props -> new BackpackItem(ModBlocks.LEATHER_BACKPACK.get(), props.stacksTo(1), BackpackItem.LEATHER_POCKETS));
    public static final DeferredItem<BackpackItem> TACTICAL_BACKPACK = ITEMS.registerItem("tactical_backpack",
            props -> new BackpackItem(ModBlocks.TACTICAL_BACKPACK.get(), props.stacksTo(1), BackpackItem.TACTICAL_POCKETS));

    // === СНАРЯЖЕНИЕ ИГРОКА ===
    /** Календарь: кладётся в слот календаря рюкзака (кнопка календаря в инвентаре, дата в HUD). */
    public static final DeferredItem<Item> CALENDAR = ITEMS.registerItem("calendar", props -> new Item(props.stacksTo(1)));
    /** Атлас: кладётся в слот атласа рюкзака (миникарта в HUD и полноэкранная карта). */
    public static final DeferredItem<Item> ATLAS = ITEMS.registerItem("atlas", props -> new Item(props.stacksTo(1)));
    /** Пояс: носится в слоте пояса, при смерти остаётся у игрока вместе с флягой (см. BeltHandler). */
    public static final DeferredItem<Item> BELT = ITEMS.registerItem("belt", props -> new Item(props.stacksTo(1)));
    /** Фляга для питьевой воды: кладётся в окно пояса. */
    public static final DeferredItem<FlaskItem> FLASK = ITEMS.registerItem("flask", props -> new FlaskItem(props.stacksTo(1)));
    /** Бурдюк на 3 глотка. */
    public static final DeferredItem<FlaskItem> WATERSKIN = ITEMS.registerItem("waterskin", props -> new FlaskItem(props.stacksTo(1), 3));
    /** Цинковый лист: как железный лист Create, но из цинка. */
    public static final DeferredItem<Item> ZINC_SHEET = ITEMS.registerSimpleItem("zinc_sheet");
    /** Кремнёвые ножницы: стригут овец и листву, как ванильные, но из кремня. */
    public static final DeferredItem<ShearsItem> FLINT_SHEARS = ITEMS.registerItem("flint_shears",
            props -> new ShearsItem(props.durability(96)));
    /** Кошелёк на 8 видов монет: носится в слоте кошелька. */
    public static final DeferredItem<WalletItem> WALLET = ITEMS.registerItem("wallet", props -> new WalletItem(props.stacksTo(1)));
    /** Приборы на поясе (см. BeltHandler, client/Coords): высотомер показывает высоту полосой, секстант уточняет X */
    public static final DeferredItem<Item> BRASS_ALTIMETER = ITEMS.registerItem("brass_altimeter", props -> new Item(props.stacksTo(1)));
    public static final DeferredItem<Item> SEXTANT = ITEMS.registerItem("sextant", props -> new Item(props.stacksTo(1)));
    /** Хронометр уточняет Z до чанка. */
    public static final DeferredItem<Item> CHRONOMETER = ITEMS.registerItem("chronometer", props -> new Item(props.stacksTo(1)));
    /** Мини-механизм точности (золотой лист, шестерня, вал и кусочек железа из Create): из него хронометр. */
    public static final DeferredItem<Item> MINI_PRECISION_MECHANISM = ITEMS.registerSimpleItem("mini_precision_mechanism");
    /** GPS: в любом слоте приборов пояса даёт точные координаты, два других слота при нём закрыты. */
    public static final DeferredItem<Item> GPS = ITEMS.registerItem("gps", props -> new Item(props.stacksTo(1)));

    /** Стационарный градусник. */
    public static final DeferredItem<BlockItem> THERMOMETER = ITEMS.registerItem("thermometer",
            props -> new ThermometerItem(ModBlocks.THERMOMETER.get(), props));

    // === МОНЕТЫ (по возрастанию, каждая в 10 раз дороже предыдущей; в кошельке меняются сами) ===
    public static final List<DeferredItem<CoinItem>> COINS = registerCoins("copper_coin", "bronze_coin", "silver_coin", "gold_coin",
            "platinum_coin", "precious_platinum_coin", "iridium_coin", "precious_iridium_coin");

    // === КАРМАНЫ РЮКЗАКА ===
    public static final DeferredItem<PocketItem> SMALL_POCKET = ITEMS.registerItem("small_pocket",
            props -> new PocketItem(props.stacksTo(16), BackpackItem.SMALL_POCKET_SLOTS));
    public static final DeferredItem<PocketItem> MEDIUM_POCKET = ITEMS.registerItem("medium_pocket",
            props -> new PocketItem(props.stacksTo(16), BackpackItem.MEDIUM_POCKET_SLOTS));
    public static final DeferredItem<PocketItem> LARGE_POCKET = ITEMS.registerItem("large_pocket",
            props -> new PocketItem(props.stacksTo(16), BackpackItem.LARGE_POCKET_SLOTS));

    // === ТЁПЛАЯ ОДЕЖДА (слоты «Тепло»; градусы тепла — climate/ClimateEvents) ===
    public static final DeferredItem<WarmClothingItem> FUR_HAT = ITEMS.registerItem("fur_hat",
            props -> new WarmClothingItem(props, 0, 15));
    public static final DeferredItem<WarmClothingItem> SHEEPSKIN_COAT = ITEMS.registerItem("sheepskin_coat",
            props -> new WarmClothingItem(props, 1, 15));
    public static final DeferredItem<WarmClothingItem> QUILTED_TROUSERS = ITEMS.registerItem("quilted_trousers",
            props -> new WarmClothingItem(props, 2, 15));
    public static final DeferredItem<WarmClothingItem> FELT_BOOTS = ITEMS.registerItem("felt_boots",
            props -> new WarmClothingItem(props, 3, 15));

    // === ЛЁГКАЯ ОДЕЖДА ДЛЯ ЖАРЫ ===
    public static final DeferredItem<HeatClothingItem> LEAF_CLOAK = ITEMS.registerItem("leaf_cloak",
            props -> new HeatClothingItem(props, 1, 2, 6));
    public static final DeferredItem<HeatClothingItem> STRAW_PANAMA = ITEMS.registerItem("straw_panama",
            props -> new HeatClothingItem(props, 0, 6, 2));
    public static final DeferredItem<BastShoesItem> BAST_SHOES = ITEMS.registerItem("bast_shoes",
            BastShoesItem::new);
    public static final DeferredItem<Item> STRAW_MAT = ITEMS.registerSimpleItem("straw_mat");

    // === КРЕМЕНЬ ===
    /** Новый кремень: ставится на землю как камушек (блок flint_pebble) и выпадает из него; ПКМ по породе — оббивка. */
    public static final DeferredItem<FlintItem> FLINT = ITEMS.registerItem("flint",
            props -> new FlintItem(ModBlocks.FLINT_PEBBLE.get(), props));

    // === ПЕРО И КОСТЬ (свои вместо ванильных: с животных и из всего лута — loot/ReplaceItemModifier) ===
    /** Модовое перо: кладётся на землю как кремень, выпадает из птиц и из блоков-перьев. */
    public static final DeferredItem<BlockItem> FEATHER = ITEMS.registerSimpleBlockItem("feather", ModBlocks.FEATHER);

    // === МУСОР (пока без функционала) ===
    public static final DeferredItem<Item> METAL_SCRAP = ITEMS.registerSimpleItem("metal_scrap");
    public static final DeferredItem<Item> PAPER_SCRAPS = ITEMS.registerSimpleItem("paper_scraps");
    public static final DeferredItem<Item> PLASTIC_WASTE = ITEMS.registerSimpleItem("plastic_waste");

    private static List<DeferredItem<CoinItem>> registerCoins(String... names) {
        List<DeferredItem<CoinItem>> coins = new ArrayList<>();
        for (int tier = 0; tier < names.length; tier++) {
            int t = tier;
            coins.add(ITEMS.registerItem(names[tier], props -> new CoinItem(props.stacksTo(99), t)));
        }
        return List.copyOf(coins);
    }

    /** Яйца призыва животных (Species), вкладка «Яйца призыва» — ModCreativeTabs.SPAWN_EGGS_TAB. */
    public static final Map<Species, DeferredItem<DeferredSpawnEggItem>> SPAWN_EGGS = new EnumMap<>(Species.class);

    static {
        for (Species species : Species.values()) {
            SPAWN_EGGS.put(species, ITEMS.registerItem(species.id + "_spawn_egg", props ->
                    new DeferredSpawnEggItem(ModAnimals.TYPES.get(species), species.eggColor, species.eggSpots, props)));
        }
    }

    /** Подушки для сидения (cushion/CushionItem), по одной на цвет шерсти. */
    public static final java.util.Map<net.minecraft.world.item.DyeColor, DeferredItem<io.github.ChanesCMD.trailcraft.cushion.CushionItem>> CUSHIONS = registerCushions();

    private static java.util.Map<net.minecraft.world.item.DyeColor, DeferredItem<io.github.ChanesCMD.trailcraft.cushion.CushionItem>> registerCushions() {
        java.util.Map<net.minecraft.world.item.DyeColor, DeferredItem<io.github.ChanesCMD.trailcraft.cushion.CushionItem>> map =
                new java.util.EnumMap<>(net.minecraft.world.item.DyeColor.class);
        for (net.minecraft.world.item.DyeColor color : net.minecraft.world.item.DyeColor.values()) {
            map.put(color, ITEMS.register(color.getName() + "_cushion",
                    () -> new io.github.ChanesCMD.trailcraft.cushion.CushionItem(new Item.Properties(), color)));
        }
        return map;
    }
}
