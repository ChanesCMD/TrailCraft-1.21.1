package io.github.ChanesCMD.trailcraft.worldgen;

import io.github.ChanesCMD.trailcraft.TrailCraft;
import io.github.ChanesCMD.trailcraft.calendar.Calendar;
import io.github.ChanesCMD.trailcraft.climate.Climate;
import io.github.ChanesCMD.trailcraft.climate.ClimateEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.levelgen.Heightmap;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.server.ServerStartedEvent;

import java.util.Set;

/**
 * Точка появления мира TrailCraft ставится только туда, где голому игроку комфортно весь год: зимой не ниже 0 °C,
 * летом не выше 40 °C (с суточным ходом и поправкой на высоту). Пустыни и чернозёмная равнина исключены явно:
 * в пустыне слишком жарко (а высоко в горах она формально проходила бы по температуре), на чернозёме зимой мороз.
 * На обычные миры (без биомов TrailCraft) не влияем.
 */
@EventBusSubscriber(modid = TrailCraft.MODID)
public final class PlayerSpawnEvents {
    private static final int SEARCH_RADIUS = 512, STEP = 16;
    /** Если рядом нет подходящего биома — более редкий, но дальний проход. */
    private static final int FAR_RADIUS = 2048, FAR_STEP = 64;
    private static final Set<ResourceLocation> BANNED = Set.of(
            id("desert"), id("red_desert"), id("chernozem_plains"));

    @SubscribeEvent
    public static void onServerStarted(ServerStartedEvent event) {
        MinecraftServer server = event.getServer();
        ServerLevel level = server.overworld();
        if (level == null || !isTrailCraftWorld(level)) {
            return;
        }
        BlockPos spawn = level.getSharedSpawnPos();
        if (isYearRoundComfortable(level, spawn)) {
            return;
        }
        BlockPos safe = findSafeSpawn(level, spawn, SEARCH_RADIUS, STEP);
        if (safe == null) {
            safe = findSafeSpawn(level, spawn, FAR_RADIUS, FAR_STEP);
        }
        if (safe != null) {
            level.setDefaultSpawnPos(safe, 0.0f);
        }
    }

    private static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(TrailCraft.MODID, path);
    }

    private static boolean isTrailCraftWorld(ServerLevel level) {
        return level.getChunkSource().getGenerator().getBiomeSource().possibleBiomes().stream()
                .anyMatch(holder -> holder.unwrapKey()
                        .map(key -> key.location().getNamespace().equals(TrailCraft.MODID))
                        .orElse(false));
    }

    private static boolean isYearRoundComfortable(ServerLevel level, BlockPos pos) {
        Holder<Biome> holder = level.getBiome(pos);
        if (holder.unwrapKey().map(ResourceKey::location).filter(BANNED::contains).isPresent()) {
            return false;
        }
        Biome biome = holder.value();
        float cooling = Math.max(0, pos.getY() - Climate.ALTITUDE_START) * Climate.ALTITUDE_COOLING;
        float winter = Climate.seasonal(biome, Calendar.Season.WINTER) - cooling - Climate.DAY_SWING;
        float summer = Climate.seasonal(biome, Calendar.Season.SUMMER) - cooling + Climate.DAY_SWING;
        return winter >= ClimateEvents.COLD_LIMIT && summer <= ClimateEvents.HEAT_LIMIT;
    }

    private static BlockPos findSafeSpawn(ServerLevel level, BlockPos origin, int radius, int step) {
        for (int r = 0; r <= radius; r += step) {
            for (int dx = -r; dx <= r; dx += step) {
                for (int dz = -r; dz <= r; dz += step) {
                    if (r > 0 && Math.max(Math.abs(dx), Math.abs(dz)) != r) {
                        continue;
                    }
                    BlockPos column = origin.offset(dx, 0, dz);
                    int y = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                            column.getX(), column.getZ());
                    BlockPos pos = new BlockPos(column.getX(), y, column.getZ());
                    if (!level.getBlockState(pos).getFluidState().isEmpty()
                            || !level.getBlockState(pos.below()).isSolid()) {
                        continue;
                    }
                    if (isYearRoundComfortable(level, pos)) {
                        return pos;
                    }
                }
            }
        }
        return null;
    }

    private PlayerSpawnEvents() {}
}
