package io.github.ChanesCMD.trailcraft.worldgen;

import io.github.ChanesCMD.trailcraft.TrailCraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.levelgen.Heightmap;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.server.ServerStartedEvent;

/**
 * В мире TrailCraft точка появления не должна оказаться в пустыне: если ванильный выбор пал
 * на trailcraft:desert / trailcraft:red_desert, ищем ближайшую безопасную сушу и переносим world spawn.
 * На обычные миры (без биомов TrailCraft) не влияем.
 */
@EventBusSubscriber(modid = TrailCraft.MODID)
public final class PlayerSpawnEvents {
    private static final int SEARCH_RADIUS = 512, STEP = 16;

    @SubscribeEvent
    public static void onServerStarted(ServerStartedEvent event) {
        MinecraftServer server = event.getServer();
        ServerLevel level = server.overworld();
        if (level == null || !isTrailCraftWorld(level)) {
            return;
        }
        BlockPos spawn = level.getSharedSpawnPos();
        if (!isDesert(level, spawn)) {
            return;
        }
        BlockPos safe = findSafeSpawn(level, spawn);
        if (safe != null) {
            level.setDefaultSpawnPos(safe, 0.0f);
        }
    }

    private static boolean isTrailCraftWorld(ServerLevel level) {
        return level.getChunkSource().getGenerator().getBiomeSource().possibleBiomes().stream()
                .anyMatch(holder -> holder.unwrapKey()
                        .map(key -> key.location().getNamespace().equals(TrailCraft.MODID))
                        .orElse(false));
    }

    private static boolean isDesert(ServerLevel level, BlockPos pos) {
        Holder<Biome> biome = level.getBiome(pos);
        return biome.unwrapKey().map(ResourceKey::location)
                .map(id -> id.equals(ResourceLocation.fromNamespaceAndPath(TrailCraft.MODID, "desert"))
                        || id.equals(ResourceLocation.fromNamespaceAndPath(TrailCraft.MODID, "red_desert")))
                .orElse(false);
    }

    private static BlockPos findSafeSpawn(ServerLevel level, BlockPos origin) {
        for (int radius = 0; radius <= SEARCH_RADIUS; radius += STEP) {
            for (int dx = -radius; dx <= radius; dx += STEP) {
                for (int dz = -radius; dz <= radius; dz += STEP) {
                    if (radius > 0 && Math.max(Math.abs(dx), Math.abs(dz)) != radius) {
                        continue;
                    }
                    BlockPos column = origin.offset(dx, 0, dz);
                    if (isDesert(level, column)) {
                        continue;
                    }
                    int y = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                            column.getX(), column.getZ());
                    BlockPos pos = new BlockPos(column.getX(), y, column.getZ());
                    if (!level.getBlockState(pos).getFluidState().isEmpty()
                            || !level.getBlockState(pos.below()).isSolid()) {
                        continue;
                    }
                    return pos;
                }
            }
        }
        return null;
    }

    private PlayerSpawnEvents() {}
}
