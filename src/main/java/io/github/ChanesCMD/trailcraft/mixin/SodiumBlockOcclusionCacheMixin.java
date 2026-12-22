package io.github.ChanesCMD.trailcraft.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Sodium скрывает боковую грань жидкости, если сосед хранит тот же объект FluidState. У пресной
 * и морской воды объекты разные, поэтому на границе рисовалась подводная стенка. Считаем любую
 * воду из #minecraft:water одинаковой для этой проверки.
 */
@Pseudo
@Mixin(targets = "net.caffeinemc.mods.sodium.client.render.chunk.compile.pipeline.BlockOcclusionCache")
public abstract class SodiumBlockOcclusionCacheMixin {
    @Inject(method = "shouldDrawFullBlockFluidSide", at = @At("HEAD"), cancellable = true)
    private void trailcraft$hideWaterSide(BlockState selfState, BlockGetter level, BlockPos pos, Direction direction,
                                           FluidState selfFluid, VoxelShape shape, CallbackInfoReturnable<Boolean> cir) {
        if (selfFluid.is(FluidTags.WATER)
                && level.getBlockState(pos.relative(direction)).getFluidState().is(FluidTags.WATER)) {
            cir.setReturnValue(false);
        }
    }
}
