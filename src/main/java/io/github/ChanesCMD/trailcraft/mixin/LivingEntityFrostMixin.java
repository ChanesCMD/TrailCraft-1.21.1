package io.github.ChanesCMD.trailcraft.mixin;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Заморозка не должна замедлять спринт. Ванильный штраф скорости от неё (-0.05 к базовым 0.1) заодно
 * роняет FOV: игрок видит, что бег «сбросился», хотя спринт ещё включён. Пока игрок спринтует, штраф
 * скорости от заморозки не добавляется; шаг и стояние замедляются как раньше.
 */
@Mixin(LivingEntity.class)
public abstract class LivingEntityFrostMixin {
    @Inject(method = "tryAddFrost", at = @At("HEAD"), cancellable = true)
    private void trailcraft$noFrostSlowWhileSprinting(CallbackInfo ci) {
        if ((Object) this instanceof Player player && player.isSprinting()) {
            ci.cancel();
        }
    }
}
