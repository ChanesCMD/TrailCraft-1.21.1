package io.github.ChanesCMD.trailcraft.block;

import com.mojang.serialization.MapCodec;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;

/**
 * Экспериментальный сужающийся ствол: толщина задаётся состоянием 4..16 пикселей.
 * Модель каждого состояния плавно переходит от этой толщины к следующей на блок выше,
 * а ветви заходят концами внутрь ствола, чтобы не было щелей.
 */
public class TaperedLogBlock extends Block {
    public static final MapCodec<TaperedLogBlock> CODEC = simpleCodec(TaperedLogBlock::new);
    public static final int MIN_THICKNESS = 4, MAX_THICKNESS = 16;
    public static final IntegerProperty THICKNESS = IntegerProperty.create("thickness", MIN_THICKNESS, MAX_THICKNESS);

    public TaperedLogBlock(BlockBehaviour.Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(THICKNESS, MAX_THICKNESS));
    }

    @Override
    protected MapCodec<? extends Block> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(THICKNESS);
    }
}
