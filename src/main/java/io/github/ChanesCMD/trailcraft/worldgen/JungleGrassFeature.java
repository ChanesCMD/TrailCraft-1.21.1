package io.github.ChanesCMD.trailcraft.worldgen;

import io.github.ChanesCMD.trailcraft.init.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.DoublePlantBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/**
 * Джунглевая трава только на почве: проверяет блок под собой, поэтому не висит в воздухе
 * и не растёт на кронах. Ставит нижнюю и верхнюю половины сразу.
 */
public class JungleGrassFeature extends Feature<NoneFeatureConfiguration> {
    public JungleGrassFeature() {
        super(NoneFeatureConfiguration.CODEC);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        BlockPos origin = context.origin();
        // heightmap может указывать выше кроны/склона: ищем вниз именно почву, а не ставим в воздух.
        BlockPos ground = origin.below();
        int minY = level.getMinBuildHeight();
        int searched = 0;
        while (ground.getY() > minY && searched++ < 40
                && !level.getBlockState(ground).is(BlockTags.DIRT)
                && !level.getBlockState(ground).is(ModBlocks.SILT.get())) {
            ground = ground.below();
        }
        if (!level.getBlockState(ground).is(BlockTags.DIRT)
                && !level.getBlockState(ground).is(ModBlocks.SILT.get())) {
            return false;
        }
        BlockPos pos = ground.above();
        BlockState at = level.getBlockState(pos);
        if (!at.isAir()
                && !at.is(ModBlocks.GRASS_SMALL.get())
                && !at.is(ModBlocks.GRASS_MEDIUM.get())
                && !at.is(ModBlocks.GRASS_TALL.get())) {
            return false;
        }
        if (!level.isEmptyBlock(pos.above())) {
            return false;
        }
        BlockState lower = ModBlocks.JUNGLE_GRASS.get().defaultBlockState()
                .setValue(DoublePlantBlock.HALF, DoubleBlockHalf.LOWER);
        BlockState upper = ModBlocks.JUNGLE_GRASS.get().defaultBlockState()
                .setValue(DoublePlantBlock.HALF, DoubleBlockHalf.UPPER);
        level.setBlock(pos, lower, 3);
        level.setBlock(pos.above(), upper, 3);
        return true;
    }
}
