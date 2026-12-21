package io.github.ChanesCMD.trailcraft.block;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.github.ChanesCMD.trailcraft.worldgen.ExperimentalTree;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.SaplingBlock;
import net.minecraft.world.level.block.grower.TreeGrower;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Саженец экспериментального дерева. В отличие от обычных саженцев не ходит в configured_feature,
 * а сразу строит дерево через {@link ExperimentalTree}: так новая фича не ломает загрузку реестров,
 * если ресурсы обновились у уже запущенной игры.
 */
public class ExperimentalTreeSaplingBlock extends SaplingBlock {
    public static final MapCodec<ExperimentalTreeSaplingBlock> CODEC = RecordCodecBuilder.mapCodec(instance ->
            instance.group(TreeGrower.CODEC.fieldOf("tree").forGetter(block -> block.treeGrower), propertiesCodec())
                    .apply(instance, ExperimentalTreeSaplingBlock::new));

    public ExperimentalTreeSaplingBlock(TreeGrower treeGrower, BlockBehaviour.Properties properties) {
        super(treeGrower, properties);
    }

    @Override
    public MapCodec<? extends SaplingBlock> codec() {
        return CODEC;
    }

    @Override
    public void advanceTree(ServerLevel level, BlockPos pos, BlockState state, RandomSource random) {
        if (state.getValue(STAGE) == 0) {
            level.setBlock(pos, state.cycle(STAGE), 4);
        } else {
            ExperimentalTree.grow(level, pos, random);
        }
    }
}
