package io.github.ChanesCMD.trailcraft.worldgen;

import io.github.ChanesCMD.trailcraft.block.HighDenseGrassBlock;
import io.github.ChanesCMD.trailcraft.init.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.DoublePlantBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/**
 * Распределение травы в джунглевых лесах по всей площади чанка:
 * 35% густая, 30% высокая густая, 15% высокая, 10% средняя, 10% без травы.
 */
public class JungleGrassDistributionFeature extends Feature<NoneFeatureConfiguration> {
    public JungleGrassDistributionFeature() {
        super(NoneFeatureConfiguration.CODEC);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        int baseX = context.origin().getX() & ~15;
        int baseZ = context.origin().getZ() & ~15;
        boolean placed = false;
        for (int dx = 0; dx < 16; dx++) {
            for (int dz = 0; dz < 16; dz++) {
                int x = baseX + dx;
                int z = baseZ + dz;
                int y = level.getHeight(Heightmap.Types.WORLD_SURFACE, x, z);
                BlockPos pos = new BlockPos(x, y, z);
                if (!level.isEmptyBlock(pos) || !soil(level.getBlockState(pos.below()))) {
                    continue;
                }
                int roll = context.random().nextInt(100);
                if (roll < 35) {
                    placed |= placeDouble(level, pos);
                } else if (roll < 65) {
                    placed |= placeHigh(level, pos);
                } else if (roll < 80) {
                    placed |= placeSimple(level, pos, ModBlocks.GRASS_TALL.get().defaultBlockState());
                } else if (roll < 90) {
                    placed |= placeSimple(level, pos, ModBlocks.GRASS_MEDIUM.get().defaultBlockState());
                }
                // 90..99 — оставляем без травы
            }
        }
        return placed;
    }

    private static boolean placeDouble(WorldGenLevel level, BlockPos pos) {
        BlockState lower = ModBlocks.DENSE_GRASS.get().defaultBlockState()
                .setValue(DoublePlantBlock.HALF, DoubleBlockHalf.LOWER);
        if (!level.isEmptyBlock(pos.above()) || !lower.canSurvive(level, pos)) {
            return false;
        }
        BlockState upper = ModBlocks.DENSE_GRASS.get().defaultBlockState()
                .setValue(DoublePlantBlock.HALF, DoubleBlockHalf.UPPER);
        level.setBlock(pos, lower, 3);
        level.setBlock(pos.above(), upper, 3);
        return true;
    }

    private static boolean placeHigh(WorldGenLevel level, BlockPos pos) {
        BlockState base = ModBlocks.HIGH_DENSE_GRASS.get().defaultBlockState();
        if (!level.isEmptyBlock(pos.above()) || !level.isEmptyBlock(pos.above(2))
                || !base.canSurvive(level, pos)) {
            return false;
        }
        level.setBlock(pos, base.setValue(HighDenseGrassBlock.PART, 0), 3);
        level.setBlock(pos.above(), base.setValue(HighDenseGrassBlock.PART, 1), 3);
        level.setBlock(pos.above(2), base.setValue(HighDenseGrassBlock.PART, 2), 3);
        return true;
    }

    private static boolean placeSimple(WorldGenLevel level, BlockPos pos, BlockState state) {
        if (!state.canSurvive(level, pos)) {
            return false;
        }
        level.setBlock(pos, state, 3);
        return true;
    }

    private static boolean soil(BlockState state) {
        return state.is(BlockTags.DIRT) || state.is(ModBlocks.SILT.get());
    }
}
