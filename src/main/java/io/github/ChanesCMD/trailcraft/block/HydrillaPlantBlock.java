package io.github.ChanesCMD.trailcraft.block;

import com.mojang.serialization.MapCodec;
import io.github.ChanesCMD.trailcraft.init.ModBlocks;
import net.minecraft.world.level.block.GrowingPlantHeadBlock;
import net.minecraft.world.level.block.KelpPlantBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;

/** Стебель гидраллы; без предмета, растёт под головой {@link HydrillaBlock}. */
public class HydrillaPlantBlock extends KelpPlantBlock {
    public static final MapCodec<HydrillaPlantBlock> CODEC = simpleCodec(HydrillaPlantBlock::new);

    public HydrillaPlantBlock(BlockBehaviour.Properties properties) {
        super(properties);
    }

    @Override
    @SuppressWarnings("unchecked")
    public MapCodec<KelpPlantBlock> codec() {
        return (MapCodec<KelpPlantBlock>) (MapCodec<?>) CODEC;
    }

    @Override
    protected GrowingPlantHeadBlock getHeadBlock() {
        return (GrowingPlantHeadBlock) ModBlocks.HYDRALLA.get();
    }

    @Override
    protected FluidState getFluidState(BlockState state) {
        return Fluids.WATER.getSource(false);
    }
}
