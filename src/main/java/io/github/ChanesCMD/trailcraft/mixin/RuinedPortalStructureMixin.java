package io.github.ChanesCMD.trailcraft.mixin;

import net.minecraft.core.Holder;
import net.minecraft.core.QuartPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.structures.RuinedPortalStructure;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Optional;

/**
 * В наземных биомах TrailCraft разрушенные порталы не генерируются.
 * В аду (ванильные биомы с namespace minecraft) они остаются.
 */
@Mixin(RuinedPortalStructure.class)
public abstract class RuinedPortalStructureMixin {
    @Inject(method = "findGenerationPoint", at = @At("HEAD"), cancellable = true)
    private void trailcraft$noRuinedPortalInTrailcraft(Structure.GenerationContext context,
                                                       CallbackInfoReturnable<Optional<Structure.GenerationStub>> cir) {
        int x = QuartPos.fromBlock(context.chunkPos().getMinBlockX() + 8);
        int z = QuartPos.fromBlock(context.chunkPos().getMinBlockZ() + 8);
        int surface = context.chunkGenerator().getBaseHeight(context.chunkPos().getMinBlockX() + 8,
                context.chunkPos().getMinBlockZ() + 8, Heightmap.Types.WORLD_SURFACE_WG,
                context.heightAccessor(), context.randomState());
        Holder<Biome> biome = context.biomeSource().getNoiseBiome(x, QuartPos.fromBlock(surface), z,
                context.randomState().sampler());
        ResourceLocation id = biome.unwrapKey().map(key -> key.location()).orElse(null);
        if (id != null && "trailcraft".equals(id.getNamespace())) {
            cir.setReturnValue(Optional.empty());
        }
    }
}
