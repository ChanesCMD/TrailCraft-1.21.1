package io.github.ChanesCMD.trailcraft.worldgen;

import io.github.ChanesCMD.trailcraft.init.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Deque;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Водосбор: на глиняном пятне с шансом 66% появляется кучка из 3–6 цветков.
 * Решение принимается один раз на пятно (по его стартовому чанку), а не на каждый чанк.
 */
public class ColumbineFeature extends Feature<NoneFeatureConfiguration> {
    private static final int SEARCH_RADIUS = 8;
    private static final int SEARCH_DOWN = 9;
    private static final int MAX_PATCH = 256;

    public ColumbineFeature() {
        super(NoneFeatureConfiguration.CODEC);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        BlockPos origin = context.origin();
        RandomSource random = context.random();
        BlockPos start = findClayNear(level, origin, SEARCH_RADIUS);
        if (start == null) {
            return false;
        }
        List<BlockPos> patch = patch(level, start);
        if (patch.isEmpty()) {
            return false;
        }

        int anchorX = Integer.MAX_VALUE;
        int anchorZ = Integer.MAX_VALUE;
        for (BlockPos pos : patch) {
            anchorX = Math.min(anchorX, pos.getX());
            anchorZ = Math.min(anchorZ, pos.getZ());
        }
        int currentChunkX = origin.getX() >> 4;
        int currentChunkZ = origin.getZ() >> 4;
        if ((anchorX >> 4) != currentChunkX || (anchorZ >> 4) != currentChunkZ) {
            return false;
        }
        long hash = level.getSeed()
                ^ ((long) anchorX * 341873128712L)
                ^ ((long) anchorZ * 132897987541L);
        hash ^= hash >>> 33;
        hash *= 0xFF51AFD7ED558CCDL;
        hash ^= hash >>> 33;
        if (Math.floorMod(hash, 100L) >= 66L) {
            return false;
        }

        Collections.shuffle(patch, new java.util.Random(random.nextLong()));
        int wanted = 3 + random.nextInt(4);
        int placed = 0;
        for (BlockPos ground : patch) {
            if (placed >= wanted) {
                break;
            }
            BlockPos lower = ground.above();
            BlockState at = level.getBlockState(lower);
            if (!at.isAir()
                    && !at.is(ModBlocks.GRASS_SMALL.get())
                    && !at.is(ModBlocks.GRASS_MEDIUM.get())
                    && !at.is(ModBlocks.GRASS_TALL.get())
                    && !at.is(ModBlocks.GRASS_DOUBLE.get())
                    && !at.is(ModBlocks.GRASS_DENSE.get())) {
                continue;
            }
            if (!level.isEmptyBlock(lower.above())) {
                continue;
            }
            BlockState flower = ModBlocks.COLUMBINE.get().defaultBlockState();
            if (!flower.canSurvive(level, lower)) {
                continue;
            }
            level.setBlock(lower, flower, 3);
            placed++;
        }
        return placed > 0;
    }

    private static BlockPos findClayNear(WorldGenLevel level, BlockPos center, int radius) {
        for (int dx = -radius; dx <= radius; dx++) {
            for (int dz = -radius; dz <= radius; dz++) {
                BlockPos found = clayColumn(level, center.getX() + dx, center.getZ() + dz, center.getY());
                if (found != null) {
                    return found;
                }
            }
        }
        return null;
    }

    private static BlockPos clayColumn(WorldGenLevel level, int x, int z, int y) {
        BlockPos pos = new BlockPos(x, Math.min(y + 2, level.getMaxBuildHeight() - 1), z);
        for (int step = 0; step < SEARCH_DOWN && pos.getY() > level.getMinBuildHeight(); step++, pos = pos.below()) {
            if (isClay(level.getBlockState(pos))) {
                return pos.immutable();
            }
        }
        return null;
    }

    /** Соседние глиняные клетки одного пятна. */
    private static List<BlockPos> patch(WorldGenLevel level, BlockPos start) {
        List<BlockPos> patch = new ArrayList<>();
        Set<Long> seen = new HashSet<>();
        Deque<BlockPos> queue = new ArrayDeque<>();
        queue.add(start);
        seen.add(start.asLong());
        while (!queue.isEmpty() && patch.size() < MAX_PATCH) {
            BlockPos pos = queue.removeFirst();
            patch.add(pos);
            for (int dx = -1; dx <= 1; dx++) {
                for (int dz = -1; dz <= 1; dz++) {
                    if (dx == 0 && dz == 0) {
                        continue;
                    }
                    BlockPos next = clayColumn(level, pos.getX() + dx, pos.getZ() + dz, pos.getY());
                    if (next != null && seen.add(next.asLong())) {
                        queue.add(next);
                    }
                }
            }
        }
        return patch;
    }

    private static boolean isClay(BlockState state) {
        return state.is(ModBlocks.CLAY_WHITE.get()) || state.is(ModBlocks.CLAY_BLUE.get())
                || state.is(ModBlocks.CLAY_RED.get()) || state.is(ModBlocks.CLAY_GRAY.get())
                || state.is(ModBlocks.CLAY_WHITE_GRASS.get()) || state.is(ModBlocks.CLAY_BLUE_GRASS.get())
                || state.is(ModBlocks.CLAY_RED_GRASS.get()) || state.is(ModBlocks.CLAY_GRAY_GRASS.get());
    }
}
