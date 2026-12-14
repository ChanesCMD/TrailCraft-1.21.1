package io.github.ChanesCMD.trailcraft.mixin;

import io.github.ChanesCMD.trailcraft.init.ModFluids;
import net.minecraft.tags.FluidTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.material.Fluid;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * NeoForge проверяет «игрок в воде» по типу ванильной воды (NeoForgeMod.WATER_TYPE), а не по тэгу.
 * Морская вода — свой тип (trailcraft:sea_water), поэтому её считаем ванильной водой для плавания,
 * дыхания, подводного тумана и высоты жидкости.
 */
@Mixin(Entity.class)
public abstract class EntityWaterMixin {
    @Inject(method = "isEyeInFluid(Lnet/minecraft/tags/TagKey;)Z", at = @At("RETURN"), cancellable = true)
    private void trailcraft$seaWaterEye(TagKey<Fluid> tag, CallbackInfoReturnable<Boolean> cir) {
        if (!cir.getReturnValue() && tag == FluidTags.WATER
                && ((Entity)(Object)this).isEyeInFluidType(ModFluids.SEA_WATER.type.get())) {
            cir.setReturnValue(true);
        }
    }

    @Inject(method = "updateFluidHeightAndDoFluidPushing(Lnet/minecraft/tags/TagKey;D)Z", at = @At("RETURN"), cancellable = true)
    private void trailcraft$seaWaterInWater(TagKey<Fluid> tag, double motionScale, CallbackInfoReturnable<Boolean> cir) {
        if (!cir.getReturnValue() && tag == FluidTags.WATER
                && ((Entity)(Object)this).isInFluidType(ModFluids.SEA_WATER.type.get())) {
            cir.setReturnValue(true);
        }
    }

    @Inject(method = "getFluidHeight(Lnet/minecraft/tags/TagKey;)D", at = @At("RETURN"), cancellable = true)
    private void trailcraft$seaWaterHeight(TagKey<Fluid> tag, CallbackInfoReturnable<Double> cir) {
        if (tag == FluidTags.WATER) {
            double sea = ((Entity)(Object)this).getFluidTypeHeight(ModFluids.SEA_WATER.type.get());
            if (sea > cir.getReturnValue()) {
                cir.setReturnValue(sea);
            }
        }
    }
}
