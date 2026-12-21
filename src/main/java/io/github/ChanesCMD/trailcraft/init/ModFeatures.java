package io.github.ChanesCMD.trailcraft.init;

import io.github.ChanesCMD.trailcraft.TrailCraft;
import io.github.ChanesCMD.trailcraft.worldgen.BiomeSoilProvider;
import io.github.ChanesCMD.trailcraft.worldgen.CocoaPodFeature;
import io.github.ChanesCMD.trailcraft.worldgen.ColumbineFeature;
import io.github.ChanesCMD.trailcraft.worldgen.ExperimentalTreeFeature;
import io.github.ChanesCMD.trailcraft.worldgen.FallenBranchFeature;
import io.github.ChanesCMD.trailcraft.worldgen.HighDenseGrassFeature;
import io.github.ChanesCMD.trailcraft.worldgen.JungleGrassDistributionFeature;
import io.github.ChanesCMD.trailcraft.worldgen.JungleGrassFeature;
import io.github.ChanesCMD.trailcraft.worldgen.LoosePebbleFeature;
import io.github.ChanesCMD.trailcraft.worldgen.NuggetDepositFeature;
import io.github.ChanesCMD.trailcraft.worldgen.OilLakeFeature;
import io.github.ChanesCMD.trailcraft.worldgen.PondFeature;
import io.github.ChanesCMD.trailcraft.worldgen.TallSeaweedFeature;
import io.github.ChanesCMD.trailcraft.worldgen.TrailTreeConfig;
import io.github.ChanesCMD.trailcraft.worldgen.TrailTreeFeature;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.LakeFeature;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProviderType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/** Фичеры генерации мира. Настройки частоты — в data/trailcraft/worldgen/placed_feature. */
public final class ModFeatures {
    public static final DeferredRegister<Feature<?>> FEATURES = DeferredRegister.create(Registries.FEATURE, TrailCraft.MODID);

    public static final DeferredHolder<Feature<?>, Feature<NoneFeatureConfiguration>> LOOSE_PEBBLE =
            FEATURES.register("loose_pebble", LoosePebbleFeature::new);
    public static final DeferredHolder<Feature<?>, Feature<NoneFeatureConfiguration>> FALLEN_BRANCH =
            FEATURES.register("fallen_branch", FallenBranchFeature::new);
    /** Джунглевая трава: только на почве, сразу двумя половинами. */
    public static final DeferredHolder<Feature<?>, Feature<NoneFeatureConfiguration>> DENSE_GRASS =
            FEATURES.register("dense_grass", JungleGrassFeature::new);
    public static final DeferredHolder<Feature<?>, Feature<NoneFeatureConfiguration>> HIGH_DENSE_GRASS =
            FEATURES.register("high_dense_grass", HighDenseGrassFeature::new);
    public static final DeferredHolder<Feature<?>, Feature<NoneFeatureConfiguration>> JUNGLE_GRASS_DISTRIBUTION =
            FEATURES.register("jungle_grass_distribution", JungleGrassDistributionFeature::new);
    public static final DeferredHolder<Feature<?>, Feature<LakeFeature.Configuration>> OIL_LAKE =
            FEATURES.register("oil_lake", () -> new OilLakeFeature(LakeFeature.Configuration.CODEC));
    /** Водосбор: кучка на глиняном пятне. */
    public static final DeferredHolder<Feature<?>, Feature<NoneFeatureConfiguration>> COLUMBINE =
            FEATURES.register("columbine", ColumbineFeature::new);

    /** Самородок на поверхности и большая жила его руды под ним. */
    public static final DeferredHolder<Feature<?>, Feature<NuggetDepositFeature.Config>> NUGGET_DEPOSIT =
            FEATURES.register("nugget_deposit", NuggetDepositFeature::new);

    /** Озерцо на равнине: 1–5 блоков воды вровень с землёй. */
    public static final DeferredHolder<Feature<?>, Feature<NoneFeatureConfiguration>> POND =
            FEATURES.register("pond", PondFeature::new);

    /** Стручки какао на стволах пальм и эбеновых деревьев. */
    public static final DeferredHolder<Feature<?>, Feature<NoneFeatureConfiguration>> COCOA_PODS =
            FEATURES.register("cocoa_pods", CocoaPodFeature::new);

    /** Заросли длинной водоросли на дне океанов и рек. */
    public static final DeferredHolder<Feature<?>, Feature<NoneFeatureConfiguration>> TALL_SEAWEED =
            FEATURES.register("tall_seaweed", TallSeaweedFeature::new);

    public static final DeferredHolder<Feature<?>, Feature<TrailTreeConfig>> TRAIL_TREE =
            FEATURES.register("trail_tree", TrailTreeFeature::new);

    /** Экспериментальное дерево из собственного саженца: сужающийся ствол и ветви, без стадий роста. */
    public static final DeferredHolder<Feature<?>, Feature<NoneFeatureConfiguration>> EXPERIMENTAL_TREE =
            FEATURES.register("experimental_tree", ExperimentalTreeFeature::new);

    /** Провайдеры блоков для генерации: земля под азалией — по почве биома (worldgen/BiomeSoilProvider). */
    public static final DeferredRegister<BlockStateProviderType<?>> STATE_PROVIDERS =
            DeferredRegister.create(Registries.BLOCK_STATE_PROVIDER_TYPE, TrailCraft.MODID);
    public static final DeferredHolder<BlockStateProviderType<?>, BlockStateProviderType<BiomeSoilProvider>> BIOME_SOIL =
            STATE_PROVIDERS.register("biome_soil", () -> new BlockStateProviderType<>(BiomeSoilProvider.CODEC));

    private ModFeatures() {}
}
