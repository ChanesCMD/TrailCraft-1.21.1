package io.github.ChanesCMD.trailcraft.worldgen;

import io.github.ChanesCMD.trailcraft.block.HighDenseGrassBlock;
import io.github.ChanesCMD.trailcraft.init.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/** Ставит трёхблочную густую траву целиком: низ, середину и верх. */
public class HighDenseGrassFeature extends Feature<NoneFeatureConfiguration> {
    public HighDenseGrassFeature() {
        super(NoneFeatureConfiguration.CODEC);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        BlockPos origin = context.origin();
        BlockState base = ModBlocks.HIGH_DENSE_GRASS.get().defaultBlockState();
        if (!base.canSurvive(level, origin)) {
            return false;
        }
        level.setBlock(origin, base.setValue(HighDenseGrassBlock.PART, 0), 3);
        BlockPos middle = origin.above();
        if (level.isEmptyBlock(middle)) {
            level.setBlock(middle, base.setValue(HighDenseGrassBlock.PART, 1), 3);
            BlockPos top = middle.above();
            if (level.isEmptyBlock(top)) {
                level.setBlock(top, base.setValue(HighDenseGrassBlock.PART, 2), 3);
            }
        }
        return true;
    }
}
