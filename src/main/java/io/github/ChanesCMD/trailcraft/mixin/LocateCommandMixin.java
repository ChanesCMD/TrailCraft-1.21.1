package io.github.ChanesCMD.trailcraft.mixin;

import com.mojang.datafixers.util.Pair;
import io.github.ChanesCMD.trailcraft.TrailCraft;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.arguments.ResourceOrTagArgument;
import net.minecraft.commands.arguments.ResourceOrTagKeyArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.server.commands.LocateCommand;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.Structure;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.time.Duration;

/** /locate biome показывает и телепортирует на поверхность, а не на пещерный слой находки. */
@Mixin(LocateCommand.class)
public abstract class LocateCommandMixin {
    /** В TrailCraft разрушенных порталов нет: не ищем их по всему миру и не подвешиваем игру. */
    @Inject(method = "locateStructure", at = @At("HEAD"), cancellable = true)
    private static void trailcraft$noRuinedPortalLocate(CommandSourceStack source,
                                                        ResourceOrTagKeyArgument.Result<Structure> result,
                                                        CallbackInfoReturnable<Integer> cir) {
        if (source.getLevel().dimension() != Level.OVERWORLD) {
            return;
        }
        boolean trailcraftWorld = source.getLevel().getChunkSource().getGenerator().getBiomeSource()
                .possibleBiomes().stream()
                .anyMatch(holder -> holder.unwrapKey()
                        .map(key -> TrailCraft.MODID.equals(key.location().getNamespace())).orElse(false));
        if (!trailcraftWorld) {
            return;
        }
        boolean ruined = result.unwrap().left()
                .map(key -> key.location().getPath().startsWith("ruined_portal")).orElse(false);
        if (ruined) {
            source.sendFailure(Component.translatable("commands.locate.structure.not_found", result.asPrintable()));
            cir.setReturnValue(0);
        }
    }

    @Redirect(method = "locateBiome",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/server/commands/LocateCommand;showLocateResult(Lnet/minecraft/commands/CommandSourceStack;Lnet/minecraft/commands/arguments/ResourceOrTagArgument$Result;Lnet/minecraft/core/BlockPos;Lcom/mojang/datafixers/util/Pair;Ljava/lang/String;ZLjava/time/Duration;)I"))
    private static int trailcraft$surfaceResult(CommandSourceStack source,
                                                ResourceOrTagArgument.Result<?> result,
                                                BlockPos origin,
                                                Pair<BlockPos, ? extends Holder<?>> found,
                                                String key, boolean includeY, Duration duration) {
        BlockPos pos = found.getFirst();
        // Без загрузки чанка heightmap может вернуть минимум мира (-64) — телепорт уходит под бедрок.
        source.getLevel().getChunk(pos.getX() >> 4, pos.getZ() >> 4,
                net.minecraft.world.level.chunk.status.ChunkStatus.FULL, true);
        int y = source.getLevel().getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, pos.getX(), pos.getZ());
        y = Math.max(y, source.getLevel().getMinBuildHeight() + 2);
        Pair<BlockPos, ? extends Holder<?>> surface = Pair.of(
                new BlockPos(pos.getX(), y, pos.getZ()), found.getSecond());
        return LocateCommand.showLocateResult(source, result, origin, surface, key, includeY, duration);
    }
}
