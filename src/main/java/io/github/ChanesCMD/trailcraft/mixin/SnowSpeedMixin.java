package io.github.ChanesCMD.trailcraft.mixin;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SnowLayerBlock;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Снег (слои, minecraft:snow) замедляет движение на 15 %: у ванильного блока speedFactor 1, поэтому подменяем его
 * на 0.85. Полный снежный блок (snow_block) не трогаем — им строят.
 */
@Mixin(Block.class)
public abstract class SnowSpeedMixin {
    @Inject(method = "getSpeedFactor", at = @At("HEAD"), cancellable = true)
    private void trailcraft$snowSpeedFactor(CallbackInfoReturnable<Float> cir) {
        if ((Object) this instanceof SnowLayerBlock) {
            cir.setReturnValue(0.85f);
        }
    }
}
