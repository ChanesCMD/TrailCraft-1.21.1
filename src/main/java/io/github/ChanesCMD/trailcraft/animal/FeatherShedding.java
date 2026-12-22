package io.github.ChanesCMD.trailcraft.animal;

import io.github.ChanesCMD.trailcraft.TrailCraft;
import io.github.ChanesCMD.trailcraft.block.FeatherBlock;
import io.github.ChanesCMD.trailcraft.block.SnowCover;
import io.github.ChanesCMD.trailcraft.init.ModAttachments;
import io.github.ChanesCMD.trailcraft.init.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.Chicken;
import net.minecraft.world.entity.animal.Parrot;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SnowLayerBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;

/**
 * Птицы (куры, гуси, утки, индюки, глухари, попугаи; вороны и вороны исключены) роняют
 * перья на землю. Не больше 8 за жизнь и не больше 5 в чанке. Само с кд 20 дней, при уроне —
 * через 2 дня. Перо ложится только на пустую клетку над твёрдой землёй или под снежный слой;
 * на траву не ложится.
 */
@EventBusSubscriber(modid = TrailCraft.MODID)
public final class FeatherShedding {
    public static final int MAX_PER_BIRD = 8;
    public static final int MAX_PER_CHUNK = 5;
    public static final long TICKS_PER_DAY = 24000L;
    public static final long NATURAL_DAYS = 20L;
    public static final long DAMAGE_DAYS = 2L;

    @SubscribeEvent
    public static void onTick(EntityTickEvent.Post event) {
        if (!(event.getEntity() instanceof LivingEntity bird) || bird.level().isClientSide || !isBird(bird)) {
            return;
        }
        ServerLevel level = (ServerLevel) bird.level();
        if (level.getGameTime() % 20L != 0L) {
            return;
        }
        FeatherState state = bird.getData(ModAttachments.BIRD_FEATHERS);
        long now = level.getDayTime();
        if (state.lastDrop() < 0L || now < state.lastDrop()) {
            bird.setData(ModAttachments.BIRD_FEATHERS, new FeatherState(state.dropped(), now));
            return;
        }
        if (now - state.lastDrop() >= NATURAL_DAYS * TICKS_PER_DAY) {
            tryDrop(level, bird, state, now);
        }
    }

    @SubscribeEvent
    public static void onDamage(LivingDamageEvent.Post event) {
        if (!(event.getEntity() instanceof LivingEntity bird) || bird.level().isClientSide
                || !isBird(bird) || event.getNewDamage() <= 0f) {
            return;
        }
        ServerLevel level = (ServerLevel) bird.level();
        FeatherState state = bird.getData(ModAttachments.BIRD_FEATHERS);
        long now = level.getDayTime();
        if (state.lastDrop() < 0L || now < state.lastDrop()) {
            bird.setData(ModAttachments.BIRD_FEATHERS, new FeatherState(state.dropped(), now));
            return;
        }
        if (now - state.lastDrop() >= DAMAGE_DAYS * TICKS_PER_DAY) {
            tryDrop(level, bird, state, now);
        }
    }

    private static boolean tryDrop(ServerLevel level, LivingEntity bird, FeatherState state, long now) {
        if (state.dropped() >= MAX_PER_BIRD) {
            return false;
        }
        DropTarget target = target(level, bird);
        if (target == null || FeatherBlock.count(level, target.pos()) >= MAX_PER_CHUNK) {
            return false;
        }
        BlockState feather = ModBlocks.FEATHER.get().defaultBlockState()
                .setValue(FeatherBlock.VARIANT, level.getRandom().nextInt(6))
                .setValue(FeatherBlock.ROTATION, level.getRandom().nextInt(4));
        if (target.snowLayers() > 0) {
            feather = feather.setValue(SnowCover.SNOW, target.snowLayers());
        }
        if (!level.setBlock(target.pos(), feather, Block.UPDATE_ALL)) {
            return false;
        }
        bird.setData(ModAttachments.BIRD_FEATHERS, state.afterDrop(now));
        return true;
    }

    /**
     * Ищет ближайшую к птице пустую клетку над твёрдой землёй или снежный слой.
     * Если на земле трава/растение или клетка занята — пера здесь не будет.
     */
    private static DropTarget target(ServerLevel level, LivingEntity bird) {
        BlockPos base = bird.blockPosition();
        int minY = level.getMinBuildHeight();
        for (int y = base.getY(); y >= minY; y--) {
            BlockPos pos = new BlockPos(base.getX(), y, base.getZ());
            BlockState state = level.getBlockState(pos);
            if (state.isAir() || state.is(Blocks.SNOW)) {
                if (pos.getY() > minY) {
                    BlockPos belowPos = pos.below();
                    if (level.getBlockState(belowPos).isFaceSturdy(level, belowPos, Direction.UP)) {
                        int layers = state.is(Blocks.SNOW) && state.hasProperty(SnowLayerBlock.LAYERS)
                                ? state.getValue(SnowLayerBlock.LAYERS) : 0;
                        return new DropTarget(pos, layers);
                    }
                }
            }
            if (state.isFaceSturdy(level, pos, Direction.UP)) {
                return null;
            }
        }
        return null;
    }

    private static boolean isBird(Entity entity) {
        if (entity instanceof FlyingBird) {
            return false;
        }
        return entity instanceof Chicken || entity instanceof Parrot;
    }

    private record DropTarget(BlockPos pos, int snowLayers) {}

    private FeatherShedding() {}
}
