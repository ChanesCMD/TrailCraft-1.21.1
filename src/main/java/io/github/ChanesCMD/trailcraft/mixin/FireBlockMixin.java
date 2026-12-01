package io.github.ChanesCMD.trailcraft.mixin;

import io.github.ChanesCMD.trailcraft.land.LandData;
import io.github.ChanesCMD.trailcraft.land.LandFlag;
import io.github.ChanesCMD.trailcraft.land.LandFlags;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.FireBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Огонь в защищённой территории не распространяется и не сжигает блоки, если флаг запрещён. */
@Mixin(FireBlock.class)
public abstract class FireBlockMixin {
    @Inject(method = "tick", at = @At("HEAD"), cancellable = true)
    private void trailcraft$protectFire(BlockState state, ServerLevel level, BlockPos pos, RandomSource random,
                                        CallbackInfo ci) {
        if (level.dimension() != Level.OVERWORLD) {
            return;
        }
        if (!LandFlags.allowed(LandData.get(level), pos.getX(), pos.getY(), pos.getZ(), LandFlag.FIRE_SPREAD)) {
            ci.cancel();
        }
    }
}
