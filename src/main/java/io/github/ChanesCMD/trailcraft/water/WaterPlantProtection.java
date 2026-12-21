package io.github.ChanesCMD.trailcraft.water;

import io.github.ChanesCMD.trailcraft.TrailCraft;
import io.github.ChanesCMD.trailcraft.init.ModAttachments;
import io.github.ChanesCMD.trailcraft.init.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.level.BlockDropsEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

import java.util.concurrent.ConcurrentLinkedQueue;

/**
 * Страховка для наших водорослей в только что загруженных морских чанках.
 *
 * <p>При приближении к новому участку моря водоросли иногда рассыпаются предметами без участия игрока —
 * предметы появляются с одинаковым возрастом, хотя опора под растениями цела. Пока точная причина в тиках
 * конвертации не найдена, не даём такому «тихому» обрыву превратиться в дроп: если водоросль сломалась не
 * сущностью (то есть не игроком и не мобом), чанк морской и только что загружен, а опора на месте — отменяем
 * дроп и возвращаем блок на следующем тике.</p>
 *
 * <p>Игрок по-прежнему может ломать водоросли вручную (у такого события есть breaker): они выпадают как
 * обычно. Ограничение по времени жизни чанка не мешает фермам и конвейерам, которые срезают водоросли позже,
 * — защита действует только на первые секунды после загрузки чанка.</p>
 */
@EventBusSubscriber(modid = TrailCraft.MODID)
public final class WaterPlantProtection {
    /** Сколько тиков после загрузки чанка считаем возможным сбой при конвертации воды. */
    private static final long SETTLE_TICKS = 40;
    private static final ConcurrentLinkedQueue<PendingRestore> PENDING = new ConcurrentLinkedQueue<>();

    private record PendingRestore(ServerLevel level, BlockPos pos, BlockState state) {}

    @SubscribeEvent
    public static void onDrops(BlockDropsEvent event) {
        if (event.getBreaker() != null || !isOurWaterPlant(event.getState())) {
            return;
        }
        ServerLevel level = event.getLevel();
        BlockPos pos = event.getPos();
        LevelChunk chunk = level.getChunkSource().getChunkNow(pos.getX() >> 4, pos.getZ() >> 4);
        if (chunk != null && (!chunk.getData(ModAttachments.SEA_WATER_DONE)
                || chunk.getInhabitedTime() > SETTLE_TICKS)) {
            return;
        }
        // chunk == null означает, что чанк ещё в процессе генерации/загрузки; именно в этот момент и
        // проявляется сбой, поэтому такой случай тоже защищаем (опору проверим ниже).
        BlockState state = event.getState();
        if (!state.canSurvive(level, pos)) {
            // Под растением уже нет опоры — это обычное поведение (например, игрок убрал блок под ним).
            return;
        }
        if (TrailCraft.LOGGER.isDebugEnabled()) {
            TrailCraft.LOGGER.debug("Автоматическое выпадение {} в {} предотвращено (чанк загружен {} тиков назад)",
                    state, pos, chunk == null ? -1 : chunk.getInhabitedTime(), new Throwable());
        }
        event.setCanceled(true);
        PENDING.add(new PendingRestore(level, pos, state));
    }

    @SubscribeEvent
    public static void onServerTick(ServerTickEvent.Post event) {
        PendingRestore pending;
        while ((pending = PENDING.poll()) != null) {
            if (!pending.level().hasChunkAt(pending.pos())) {
                continue;
            }
            BlockState current = pending.level().getBlockState(pending.pos());
            if (!current.isAir() && !current.getFluidState().isSource()
                    && !current.is(pending.state().getBlock())) {
                // Кто-то успел поставить другой блок — не затираем.
                continue;
            }
            if (!pending.state().canSurvive(pending.level(), pending.pos())) {
                continue;
            }
            pending.level().setBlock(pending.pos(), pending.state(), 3);
        }
    }

    private static boolean isOurWaterPlant(BlockState state) {
        Block block = state.getBlock();
        return block == ModBlocks.SEAWEED.get()
                || block == ModBlocks.TALL_SEAWEED.get()
                || block == ModBlocks.TALL_SEAWEED_PLANT.get();
    }

    private WaterPlantProtection() {}
}
