package io.github.ChanesCMD.trailcraft.block;

import com.mojang.serialization.MapCodec;
import io.github.ChanesCMD.trailcraft.init.ModBlocks;
import io.github.ChanesCMD.trailcraft.init.ModTags;
import io.github.ChanesCMD.trailcraft.water.Water;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.KelpBlock;
import net.minecraft.world.level.block.SimpleWaterloggedBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;

/**
 * Гидралла: пресноводное растение, растущее вверх как ламинария/водоросль. Верхний блок —
 * голова (этот класс), ниже — {@link HydrillaPlantBlock}; полив/костная мука ускоряют рост.
 */
public class HydrillaBlock extends KelpBlock implements SimpleWaterloggedBlock {
    public static final MapCodec<HydrillaBlock> CODEC = simpleCodec(HydrillaBlock::new);
    public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;

    public HydrillaBlock(BlockBehaviour.Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(WATERLOGGED, true));
    }

    @Override
    @SuppressWarnings("unchecked")
    public MapCodec<KelpBlock> codec() {
        return (MapCodec<KelpBlock>) (MapCodec<?>) CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(WATERLOGGED);
    }

    @Override
    protected Block getBodyBlock() {
        return ModBlocks.HYDRALLA_PLANT.get();
    }

    @Override
    public boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        if (level instanceof Level lvl && Water.isSalty(lvl, pos)) {
            return false;
        }
        if (!level.getFluidState(pos).is(FluidTags.WATER)) {
            return false;
        }
        BlockState below = level.getBlockState(pos.below());
        return below.is(ModBlocks.HYDRALLA_PLANT.get()) || below.is(ModBlocks.HYDRALLA.get())
                || below.is(BlockTags.DIRT) || below.is(ModTags.GRASS_PLANTABLE)
                || below.is(ModBlocks.SILT.get()) || below.is(BlockTags.SAND) || below.is(Blocks.CLAY);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        BlockPos pos = context.getClickedPos();
        Level level = context.getLevel();
        if (!level.getFluidState(pos).is(FluidTags.WATER) || Water.isSalty(level, pos)) {
            return null;
        }
        BlockState state = super.getStateForPlacement(context);
        if (state == null) {
            return null;
        }
        state = state.setValue(WATERLOGGED, true);
        return state.canSurvive(level, pos) ? state : null;
    }

    @Override
    protected FluidState getFluidState(BlockState state) {
        return state.getValue(WATERLOGGED) ? Fluids.WATER.getSource(false) : super.getFluidState(state);
    }

    @Override
    protected BlockState updateShape(BlockState state, Direction facing, BlockState facingState, LevelAccessor level,
                                     BlockPos pos, BlockPos facingPos) {
        if (state.getValue(WATERLOGGED)) {
            level.scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(level));
        }
        return super.updateShape(state, facing, facingState, level, pos, facingPos);
    }
}
