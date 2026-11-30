package io.github.ChanesCMD.trailcraft.worldgen;

import io.github.ChanesCMD.trailcraft.init.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Водосбор: если в этом месте есть глиняное пятно, ставит на нём кучку из 3–6 цветков.
 * Растёт только на глине (в том числе на глиняном дёрне).
 */
public class ColumbineFeature extends Feature<NoneFeatureConfiguration> {
    private static final int SEARCH_RADIUS = 4;
    private static final int SEARCH_DOWN = 7;

    public ColumbineFeature() {
        super(NoneFeatureConfiguration.CODEC);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        // 66% чанков с глиной получают кучку; остальные пропускаем.
        if (context.random().nextFloat() >= 0.66f) {
            return false;
        }
        WorldGenLevel level = context.level();
        BlockPos origin = context.origin();
        RandomSource random = context.random();
        List<BlockPos> clay = new ArrayList<>();
        int minY = level.getMinBuildHeight();

        for (int dx = -SEARCH_RADIUS; dx <= SEARCH_RADIUS; dx++) {
            for (int dz = -SEARCH_RADIUS; dz <= SEARCH_RADIUS; dz++) {
                BlockPos pos = origin.offset(dx, 0, dz).below();
                for (int step = 0; step < SEARCH_DOWN && pos.getY() > minY; step++, pos = pos.below()) {
                    if (isClay(level.getBlockState(pos))) {
                        clay.add(pos.immutable());
                        break;
                    }
                }
            }
        }
        if (clay.isEmpty()) {
            return false;
        }

        Collections.shuffle(clay, new java.util.Random(random.nextLong()));
        int wanted = 3 + random.nextInt(4);
        int placed = 0;
        for (BlockPos ground : clay) {
            if (placed >= wanted) {
                break;
            }
            BlockPos lower = ground.above();
            BlockState at = level.getBlockState(lower);
            if (!at.isAir()
                    && !at.is(ModBlocks.GRASS_SMALL.get())
                    && !at.is(ModBlocks.GRASS_MEDIUM.get())
                    && !at.is(ModBlocks.GRASS_TALL.get())
                    && !at.is(ModBlocks.GRASS_DENSE.get())) {
                continue;
            }
            if (!level.isEmptyBlock(lower.above())) {
                continue;
            }
            BlockState flower = ModBlocks.COLUMBINE.get().defaultBlockState();
            if (!flower.canSurvive(level, lower)) {
                continue;
            }
            level.setBlock(lower, flower, 3);
            placed++;
        }
        return placed > 0;
    }

    private static boolean isClay(BlockState state) {
        return state.is(ModBlocks.CLAY_WHITE.get()) || state.is(ModBlocks.CLAY_BLUE.get())
                || state.is(ModBlocks.CLAY_RED.get()) || state.is(ModBlocks.CLAY_GRAY.get())
                || state.is(ModBlocks.CLAY_WHITE_GRASS.get()) || state.is(ModBlocks.CLAY_BLUE_GRASS.get())
                || state.is(ModBlocks.CLAY_RED_GRASS.get()) || state.is(ModBlocks.CLAY_GRAY_GRASS.get());
    }
}
