package io.github.ChanesCMD.trailcraft.block;

import com.mojang.serialization.MapCodec;
import io.github.ChanesCMD.trailcraft.init.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DoublePlantBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;

/** Густая джунглевая трава в два блока; замедляет движение на 15 % (speedFactor 0.85). */
public class JungleGrassBlock extends DoublePlantBlock {
    public static final MapCodec<JungleGrassBlock> CODEC = simpleCodec(JungleGrassBlock::new);

    public JungleGrassBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(SnowCover.SNOW, 0));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(SnowCover.SNOW);
    }

    @Override
    protected boolean isRandomlyTicking(BlockState state) {
        return SnowCover.has(state);
    }

    @Override
    protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        SnowCover.melt(state, level, pos, random);
    }

    @Override
    public MapCodec<? extends DoublePlantBlock> codec() {
        return CODEC;
    }

    @Override
    protected boolean mayPlaceOn(BlockState state, BlockGetter level, BlockPos pos) {
        return state.is(BlockTags.DIRT) || state.is(ModBlocks.SILT.get());
    }
}
