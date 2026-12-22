package io.github.ChanesCMD.trailcraft.block.plant;

import com.mojang.serialization.MapCodec;
import io.github.ChanesCMD.trailcraft.init.ModBlocks;
import io.github.ChanesCMD.trailcraft.init.ModFluids;
import io.github.ChanesCMD.trailcraft.water.Water;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.KelpBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;

/**
 * Длинная водоросль (как ламинария): растёт вверх в толще воды, нижние части — {@link TallSeaweedPlantBlock}.
 * Верхний блок ломается и даёт длинную водоросль, из неё на костре получается сушёная.
 */
public class TallSeaweedBlock extends KelpBlock {
    public static final MapCodec<TallSeaweedBlock> CODEC = simpleCodec(TallSeaweedBlock::new);

    public TallSeaweedBlock(BlockBehaviour.Properties properties) {
        super(properties);
    }

    @Override
    @SuppressWarnings("unchecked")
    public MapCodec<KelpBlock> codec() {
        return (MapCodec<KelpBlock>) (MapCodec<?>) CODEC;
    }

    @Override
    protected Block getBodyBlock() {
        return ModBlocks.TALL_SEAWEED_PLANT.get();
    }

    /** Длинная водоросль — морская: в её блоке всегда морская вода, а не ванильная. */
    @Override
    protected FluidState getFluidState(BlockState state) {
        return ModFluids.SEA_WATER.source.get().getSource(false);
    }

    /** В пресную воду не сажаем: там водоросль содержала бы морскую воду. */
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        FluidState fluid = context.getLevel().getFluidState(context.getClickedPos());
        if (!fluid.is(Water.SEA_WATER_FLUID) || !fluid.isSource()) {
            return null;
        }
        return super.getStateForPlacement(context);
    }

    @Override
    protected boolean canGrowInto(BlockState state) {
        // ванильный келп растёт только в ванильную воду; длинная водоросль растёт и в морской
        return state.is(Blocks.WATER) || state.is(ModFluids.SEA_WATER.block.get());
    }
}
