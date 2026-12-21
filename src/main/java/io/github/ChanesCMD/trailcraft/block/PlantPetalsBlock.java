package io.github.ChanesCMD.trailcraft.block;

import io.github.ChanesCMD.trailcraft.init.ModTags;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.FarmBlock;
import net.minecraft.world.level.block.PinkPetalsBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Ковёр из мелких растений по модели и поведению розовых лепестков.
 * Отличается от ванильного только тем, что растёт и на почвах TrailCraft, а не лишь на ванильном дёрне.
 */
public class PlantPetalsBlock extends PinkPetalsBlock {
    public PlantPetalsBlock(BlockBehaviour.Properties properties) {
        super(properties);
    }

    @Override
    protected boolean mayPlaceOn(BlockState state, BlockGetter level, BlockPos pos) {
        return state.is(BlockTags.DIRT) || state.is(ModTags.GRASS_PLANTABLE)
                || state.getBlock() instanceof FarmBlock;
    }
}
