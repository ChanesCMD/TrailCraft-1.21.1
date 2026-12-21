package io.github.ChanesCMD.trailcraft.worldgen;

import io.github.ChanesCMD.trailcraft.TrailCraft;
import io.github.ChanesCMD.trailcraft.calendar.Calendar;
import io.github.ChanesCMD.trailcraft.climate.Climate;
import io.github.ChanesCMD.trailcraft.climate.ClimateEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.QuartPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ChunkLevel;
import net.minecraft.server.level.ChunkResult;
import net.minecraft.server.level.ServerChunkCache;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.TicketType;
import net.minecraft.tags.BiomeTags;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import net.minecraft.world.level.levelgen.Heightmap;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.server.ServerStartedEvent;

import java.util.Comparator;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.function.BooleanSupplier;

/**
 * Точка появления мира TrailCraft ставится только туда, где голому игроку комфортно весь год: зимой не ниже 0 °C,
 * летом не выше 40 °C (с суточным ходом и поправкой на высоту). Пустыни и чернозёмная равнина исключены явно:
 * в пустыне слишком жарко (а высоко в горах она формально проходила бы по температуре), на чернозёме зимой мороз.
 * На обычные миры (без биомов TrailCraft) не влияем.
 *
 * <p>Нельзя синхронно грузить чужие чанки ни в {@link ServerStartedEvent}, ни через {@code level.getHeight()}
 * из другого потока: запрос всё равно исполняется на серверном потоке и блокирует его на генерации. Поэтому
 * дальний поиск читает биомы по шуму без чанков, а нужный чанк запрашивает через {@code getChunkFuture()},
 * не блокируя сервер, и проверяет его уже загруженным.</p>
 */
@EventBusSubscriber(modid = TrailCraft.MODID)
public final class PlayerSpawnEvents {
    private static final int SEARCH_RADIUS = 512, STEP = 16;
    /** Если рядом нет подходящего биома — более редкий, но дальний проход. */
    private static final int FAR_RADIUS = 2048, FAR_STEP = 64;
    private static final Set<ResourceLocation> BANNED = Set.of(
            id("desert"), id("red_desert"), id("chernozem_plains"), id("sea"));
    private static final TicketType<ChunkPos> SEARCH_TICKET = TicketType.create(
            TrailCraft.MODID + ":spawn_search", Comparator.comparingLong(ChunkPos::toLong), 600);
    private static final int SEARCH_TICKET_LEVEL = ChunkLevel.byStatus(ChunkStatus.FULL);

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

        // Сначала только уже загруженные чанки: это быстро и успевает до входа игрока в мир.
        BlockPos safe = findSafeSpawnLoaded(level, spawn, SEARCH_RADIUS, STEP, server::isRunning);
        if (safe != null) {
            setSpawn(level, safe);
            return;
        }

        // Дальний поиск может генерировать чужие чанки; в фоне он не держит загрузку мира.
        TrailCraft.LOGGER.info("TrailCraft: подходящая точка появления ищется в фоне");
        Thread thread = new Thread(() -> searchSpawnInBackground(server, level, spawn), "TrailCraft spawn search");
        thread.setDaemon(true);
        thread.start();
    }

    private static void searchSpawnInBackground(MinecraftServer server, ServerLevel level, BlockPos origin) {
        try {
            ServerChunkCache cache = level.getChunkSource();
            BlockPos safe = findSafeSpawnAsync(server, level, cache, origin, SEARCH_RADIUS, STEP, server::isRunning);
            if (safe == null && server.isRunning()) {
                safe = findSafeSpawnAsync(server, level, cache, origin, FAR_RADIUS, FAR_STEP, server::isRunning);
            }
            if (safe == null) {
                TrailCraft.LOGGER.info("TrailCraft: подходящая точка появления не найдена");
                return;
            }
            BlockPos result = safe;
            if (!server.isRunning()) {
                return;
            }
            server.execute(() -> {
                if (!server.isRunning() || server.overworld() != level) {
                    return;
                }
                setSpawn(level, result);
            });
        } catch (RuntimeException e) {
            if (server.isRunning()) {
                TrailCraft.LOGGER.warn("TrailCraft: фоновый поиск точки появления прерван", e);
            }
        }
    }

    private static void setSpawn(ServerLevel level, BlockPos pos) {
        level.setDefaultSpawnPos(pos, 0.0f);
        TrailCraft.LOGGER.info("TrailCraft: точка появления перенесена в {}", pos.toShortString());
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
        return isYearRoundComfortable(level.getBiome(pos), pos.getY());
    }

    private static boolean isYearRoundComfortable(Holder<Biome> holder, int y) {
        if (isBanned(holder)) {
            return false;
        }
        Biome biome = holder.value();
        float cooling = Math.max(0, y - Climate.ALTITUDE_START) * Climate.ALTITUDE_COOLING;
        float winter = Climate.seasonal(biome, Calendar.Season.WINTER) - cooling - Climate.DAY_SWING;
        float summer = Climate.seasonal(biome, Calendar.Season.SUMMER) - cooling + Climate.DAY_SWING;
        return winter >= ClimateEvents.COLD_LIMIT && summer <= ClimateEvents.HEAT_LIMIT;
    }

    private static boolean isBanned(Holder<Biome> holder) {
        return holder.unwrapKey().map(key -> BANNED.contains(key.location())).orElse(false);
    }

    /**
     * Дешёвый предфильтр без загрузки чанка. Биом на высоте над рельефом — поверхностный: подземные биомы
     * в раскладке стоят на глубинах 0,2–0,9 и на этой высоте не выбираются.
     */
    private static boolean mayBeComfortable(ServerLevel level, BlockPos column) {
        int sampleY = level.getMaxBuildHeight() - 1;
        Holder<Biome> holder = level.getUncachedNoiseBiome(
                QuartPos.fromBlock(column.getX()), QuartPos.fromBlock(sampleY), QuartPos.fromBlock(column.getZ()));
        if (isBanned(holder) || holder.is(BiomeTags.IS_OCEAN) || holder.is(BiomeTags.IS_RIVER)) {
            return false;
        }
        Biome biome = holder.value();
        float maxCooling = Math.max(0, sampleY - Climate.ALTITUDE_START) * Climate.ALTITUDE_COOLING;
        float winter = Climate.seasonal(biome, Calendar.Season.WINTER) - Climate.DAY_SWING;
        float summer = Climate.seasonal(biome, Calendar.Season.SUMMER) + Climate.DAY_SWING;
        return winter >= ClimateEvents.COLD_LIMIT && summer <= ClimateEvents.HEAT_LIMIT + maxCooling;
    }

    private static BlockPos findSafeSpawnLoaded(
            ServerLevel level, BlockPos origin, int radius, int step, BooleanSupplier keepSearching) {
        for (int r = 0; r <= radius; r += step) {
            if (!keepSearching.getAsBoolean()) {
                return null;
            }
            for (int dx = -r; dx <= r; dx += step) {
                for (int dz = -r; dz <= r; dz += step) {
                    if (r > 0 && Math.max(Math.abs(dx), Math.abs(dz)) != r) {
                        continue;
                    }
                    if (!keepSearching.getAsBoolean()) {
                        return null;
                    }
                    BlockPos column = origin.offset(dx, 0, dz);
                    if (!level.isLoaded(column) || !mayBeComfortable(level, column)) {
                        continue;
                    }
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

    /**
     * Фоновая версия не вызывает методы уровня, которые грузят чанки на серверном потоке. Чанк запрашивается
     * futures-запросом и удерживается временным тикетом, пока серверный поток его проверяет.
     */
    private static BlockPos findSafeSpawnAsync(
            MinecraftServer server, ServerLevel level, ServerChunkCache cache,
            BlockPos origin, int radius, int step, BooleanSupplier keepSearching) {
        for (int r = 0; r <= radius; r += step) {
            if (!keepSearching.getAsBoolean()) {
                return null;
            }
            for (int dx = -r; dx <= r; dx += step) {
                for (int dz = -r; dz <= r; dz += step) {
                    if (r > 0 && Math.max(Math.abs(dx), Math.abs(dz)) != r) {
                        continue;
                    }
                    if (!keepSearching.getAsBoolean()) {
                        return null;
                    }
                    BlockPos column = origin.offset(dx, 0, dz);
                    if (!mayBeComfortable(level, column)) {
                        continue;
                    }
                    BlockPos pos = inspectCandidate(server, level, cache, column);
                    if (pos != null) {
                        return pos;
                    }
                }
            }
        }
        return null;
    }

    private static BlockPos inspectCandidate(
            MinecraftServer server, ServerLevel level, ServerChunkCache cache, BlockPos column) {
        int chunkX = column.getX() >> 4;
        int chunkZ = column.getZ() >> 4;
        ChunkPos chunkPos = new ChunkPos(chunkX, chunkZ);
        boolean ticketAdded = false;
        try {
            CompletableFuture<Void> added = new CompletableFuture<>();
            server.execute(() -> {
                cache.addRegionTicket(SEARCH_TICKET, chunkPos, SEARCH_TICKET_LEVEL, chunkPos);
                added.complete(null);
            });
            added.join();
            ticketAdded = true;

            ChunkResult<ChunkAccess> result = cache.getChunkFuture(chunkX, chunkZ, ChunkStatus.FULL, true).join();
            ChunkAccess chunk = result.orElse(null);
            if (chunk == null) {
                return null;
            }

            CompletableFuture<BlockPos> inspected = new CompletableFuture<>();
            server.execute(() -> {
                try {
                    int y = chunk.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, column.getX(), column.getZ());
                    BlockPos pos = new BlockPos(column.getX(), y, column.getZ());
                    if (!chunk.getBlockState(pos).getFluidState().isEmpty()
                            || !chunk.getBlockState(pos.below()).isSolid()) {
                        inspected.complete(null);
                        return;
                    }
                    Holder<Biome> holder = level.getUncachedNoiseBiome(
                            QuartPos.fromBlock(pos.getX()), QuartPos.fromBlock(pos.getY()), QuartPos.fromBlock(pos.getZ()));
                    inspected.complete(isYearRoundComfortable(holder, pos.getY()) ? pos : null);
                } catch (RuntimeException e) {
                    inspected.complete(null);
                }
            });
            return inspected.join();
        } catch (RuntimeException e) {
            return null;
        } finally {
            if (ticketAdded) {
                try {
                    server.execute(
                            () -> cache.removeRegionTicket(SEARCH_TICKET, chunkPos, SEARCH_TICKET_LEVEL, chunkPos));
                } catch (RuntimeException ignored) {
                }
            }
        }
    }

    private PlayerSpawnEvents() {}
}
