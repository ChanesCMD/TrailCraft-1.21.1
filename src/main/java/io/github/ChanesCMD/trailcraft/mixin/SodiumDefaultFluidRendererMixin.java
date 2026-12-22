package io.github.ChanesCMD.trailcraft.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * То же, что LiquidBlockRendererMixin, для рендерера жидкости Sodium: высота угла на границе
 * морской и пресной воды должна считаться как у одной воды. Без Sodium миксин пропускается.
 */
@Pseudo
@Mixin(targets = "net.caffeinemc.mods.sodium.client.render.chunk.compile.pipeline.DefaultFluidRenderer")
public abstract class SodiumDefaultFluidRendererMixin {
    @Inject(
            method = "fluidHeight(Lnet/minecraft/world/level/BlockAndTintGetter;Lnet/minecraft/world/level/material/Fluid;Lnet/minecraft/core/BlockPos;Lnet/minecraft/core/Direction;)F",
            at = @At("HEAD"), cancellable = true)
    private void trailcraft$waterHeight(BlockAndTintGetter level, Fluid fluid, BlockPos pos, Direction direction,
                                        CallbackInfoReturnable<Float> cir) {
        if (fluid.is(FluidTags.WATER)) {
            FluidState state = level.getFluidState(pos);
            if (state.getType().is(FluidTags.WATER)) {
                FluidState above = level.getFluidState(pos.above());
                cir.setReturnValue(above.getType().is(FluidTags.WATER) ? 1.0F : state.getOwnHeight());
            }
        }
    }
}
