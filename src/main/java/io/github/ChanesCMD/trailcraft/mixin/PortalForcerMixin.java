package io.github.ChanesCMD.trailcraft.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.border.WorldBorder;
import net.minecraft.world.level.portal.PortalForcer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Optional;

/**
 * Портал в аду привязывается к своим координатам, а не к первому найденному в радиусе 16 блоков.
 * Если ближайший портал дальше 4 блоков по X/Z, ванильный PortalForcer создаст новый на месте цели.
 */
@Mixin(PortalForcer.class)
public abstract class PortalForcerMixin {
    @Inject(method = "findClosestPortalPosition", at = @At("RETURN"), cancellable = true)
    private void trailcraft$strictNetherLink(BlockPos target, boolean isNether, WorldBorder border,
                                              CallbackInfoReturnable<Optional<BlockPos>> cir) {
        if (!isNether) {
            return;
        }
        Optional<BlockPos> found = cir.getReturnValue();
        if (found.isEmpty()) {
            return;
        }
        BlockPos portal = found.get();
        int dx = portal.getX() - target.getX();
        int dz = portal.getZ() - target.getZ();
        if (dx * dx + dz * dz > 4 * 4) {
            cir.setReturnValue(Optional.empty());
        }
    }
}
