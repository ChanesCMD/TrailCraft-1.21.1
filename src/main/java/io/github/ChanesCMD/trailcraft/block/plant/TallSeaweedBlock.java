package io.github.ChanesCMD.trailcraft.block.plant;

import com.mojang.serialization.MapCodec;
import io.github.ChanesCMD.trailcraft.init.ModBlocks;
import io.github.ChanesCMD.trailcraft.init.ModFluids;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.KelpBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;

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

    @Override
    protected boolean canGrowInto(BlockState state) {
        // ванильный келп растёт только в ванильную воду; длинная водоросль растёт и в морской
        return state.is(Blocks.WATER) || state.is(ModFluids.SEA_WATER.block.get());
    }
}
