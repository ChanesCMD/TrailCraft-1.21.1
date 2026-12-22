package io.github.ChanesCMD.trailcraft.mixin;

import net.minecraft.client.renderer.block.LiquidBlockRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Морская и пресная вода — разные жидкости, но на границе они должны выглядеть одной водой:
 * без вертикальной стенки и без провала поверхности. Раньше рендерер считал соседнюю жидкость
 * «чужой», из-за чего высота угла у границы падала до нуля, а боковая грань не скрывалась.
 * Для рендера считаем все жидкости из тега #minecraft:water (в него входит и trailcraft:sea_water)
 * одним типом. Цвет по-прежнему смешивает WaterColorMixin.
 */
@Mixin(LiquidBlockRenderer.class)
public abstract class LiquidBlockRendererMixin {
    @Inject(method = "isNeighborSameFluid", at = @At("HEAD"), cancellable = true)
    private static void trailcraft$sameWater(FluidState first, FluidState second,
                                              CallbackInfoReturnable<Boolean> cir) {
        if (first.is(FluidTags.WATER) && second.is(FluidTags.WATER)) {
            cir.setReturnValue(true);
        }
    }

    @Inject(method = "isNeighborStateHidingOverlay", at = @At("HEAD"), cancellable = true)
    private static void trailcraft$hideWaterSide(FluidState selfState, BlockState otherState, Direction neighborFace,
                                                 CallbackInfoReturnable<Boolean> cir) {
        if (selfState.is(FluidTags.WATER) && otherState.getFluidState().is(FluidTags.WATER)) {
            cir.setReturnValue(true);
        }
    }

    @Inject(
            method = "getHeight(Lnet/minecraft/world/level/BlockAndTintGetter;Lnet/minecraft/world/level/material/Fluid;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/material/FluidState;)F",
            at = @At("HEAD"), cancellable = true)
    private void trailcraft$waterHeight(BlockAndTintGetter level, Fluid fluid, BlockPos pos, BlockState blockState,
                                        FluidState fluidState, CallbackInfoReturnable<Float> cir) {
        if (fluid.is(FluidTags.WATER) && fluidState.getType().is(FluidTags.WATER)) {
            FluidState above = level.getBlockState(pos.above()).getFluidState();
            cir.setReturnValue(above.getType().is(FluidTags.WATER) ? 1.0F : fluidState.getOwnHeight());
        }
    }
}
