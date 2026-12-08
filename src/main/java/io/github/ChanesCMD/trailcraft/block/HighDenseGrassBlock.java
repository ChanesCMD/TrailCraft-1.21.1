package io.github.ChanesCMD.trailcraft.block;

import com.mojang.serialization.MapCodec;
import io.github.ChanesCMD.trailcraft.init.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.BushBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;

/**
 * Трёхблочная густая трава: нижняя часть ставит над собой middle и upper.
 * Один блок-предмет, три блока в мире.
 */
public class HighDenseGrassBlock extends BushBlock {
    public static final MapCodec<HighDenseGrassBlock> CODEC = simpleCodec(HighDenseGrassBlock::new);
    public static final IntegerProperty PART = IntegerProperty.create("part", 0, 2);

    public HighDenseGrassBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(PART, 0).setValue(SnowCover.SNOW, 0));
    }

    @Override
    public MapCodec<? extends BushBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(PART, SnowCover.SNOW);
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
    public BlockState getStateForPlacement(net.minecraft.world.item.context.BlockPlaceContext context) {
        return defaultBlockState().setValue(PART, 0);
    }

    @Override
    public void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean movedByPiston) {
        super.onPlace(state, level, pos, oldState, movedByPiston);
        if (level.isClientSide || state.getValue(PART) != 0) {
            return;
        }
        BlockPos middle = pos.above();
        BlockPos upper = middle.above();
        if (level.isEmptyBlock(middle)) {
            level.setBlock(middle, state.setValue(PART, 1), Block.UPDATE_CLIENTS);
        }
        if (level.isEmptyBlock(upper)) {
            level.setBlock(upper, state.setValue(PART, 2), Block.UPDATE_CLIENTS);
        }
    }

    @Override
    protected boolean mayPlaceOn(BlockState state, BlockGetter level, BlockPos pos) {
        return state.is(BlockTags.DIRT) || state.is(ModBlocks.SILT.get());
    }

    @Override
    public boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        int part = state.getValue(PART);
        if (part == 0) {
            return mayPlaceOn(level.getBlockState(pos.below()), level, pos.below());
        }
        BlockState below = level.getBlockState(pos.below());
        return below.is(this) && below.getValue(PART) == part - 1;
    }

    @Override
    protected BlockState updateShape(BlockState state, Direction direction, BlockState neighbor,
                                      LevelAccessor level, BlockPos pos, BlockPos neighborPos) {
        if (direction == Direction.DOWN && state.getValue(PART) > 0 && !canSurvive(state, level, pos)) {
            return Blocks.AIR.defaultBlockState();
        }
        return super.updateShape(state, direction, neighbor, level, pos, neighborPos);
    }

    @Override
    public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        if (!state.is(newState.getBlock()) && !level.isClientSide) {
            int part = state.getValue(PART);
            if (part < 2) {
                BlockPos above = pos.above();
                if (level.getBlockState(above).is(this)) {
                    level.setBlock(above, Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS);
                }
            }
            if (part > 0) {
                BlockPos below = pos.below();
                if (level.getBlockState(below).is(this)) {
                    level.setBlock(below, Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS);
                }
            }
        }
        super.onRemove(state, level, pos, newState, movedByPiston);
    }
}
