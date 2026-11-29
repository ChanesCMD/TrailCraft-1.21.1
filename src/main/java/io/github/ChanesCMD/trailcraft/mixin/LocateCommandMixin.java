package io.github.ChanesCMD.trailcraft.mixin;

import com.mojang.datafixers.util.Pair;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.arguments.ResourceOrTagArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.server.commands.LocateCommand;
import net.minecraft.world.level.levelgen.Heightmap;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import java.time.Duration;

/** /locate biome показывает и телепортирует на поверхность, а не на пещерный слой находки. */
@Mixin(LocateCommand.class)
public abstract class LocateCommandMixin {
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
