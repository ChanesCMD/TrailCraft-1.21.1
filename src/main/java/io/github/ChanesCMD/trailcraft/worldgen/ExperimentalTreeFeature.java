package io.github.ChanesCMD.trailcraft.worldgen;

import io.github.ChanesCMD.trailcraft.block.TaperedLogBlock;
import io.github.ChanesCMD.trailcraft.block.ThinLogBlock;
import io.github.ChanesCMD.trailcraft.init.ModTestTree;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Одно экспериментальное дерево: ствол из 14 блоков с толщиной 16→4 пикселя, десять сужающихся ветвей
 * (6→4 пикселя) и листва. Растёт сразу из своего саженца, без постепенных стадий. Обычные деревья не затрагивает.
 */
public class ExperimentalTreeFeature extends Feature<NoneFeatureConfiguration> {
    private static final int TRUNK_HEIGHT = 14;

    public ExperimentalTreeFeature() {
        super(NoneFeatureConfiguration.CODEC);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> ctx) {
        WorldGenLevel level = ctx.level();
        BlockPos base = ctx.origin();
        if (!level.getBlockState(base.below()).is(BlockTags.DIRT)) {
            return false;
        }
        Builder builder = new Builder(level, ctx.random(), base);
        if (!builder.grow()) {
            return false;
        }
        builder.commit();
        return true;
    }

    private static final class Builder {
        final WorldGenLevel level;
        final RandomSource random;
        final BlockPos base;
        final Map<BlockPos, BlockState> logs = new LinkedHashMap<>();
        final Set<BlockPos> leaves = new HashSet<>();

        Builder(WorldGenLevel level, RandomSource random, BlockPos base) {
            this.level = level;
            this.random = random;
            this.base = base;
        }

        boolean grow() {
            for (int y = 0; y < TRUNK_HEIGHT; y++) {
                BlockPos p = base.above(y);
                if (y > 0 && !free(p)) {
                    return false;
                }
                int thickness = Math.max(TaperedLogBlock.MIN_THICKNESS, TaperedLogBlock.MAX_THICKNESS - y);
                BlockState state = ModTestTree.TRUNK.get().defaultBlockState()
                        .setValue(TaperedLogBlock.THICKNESS, thickness);
                logs.put(p.immutable(), state);
                leaves.remove(p);
            }
            branch(4, Direction.NORTH, 4);
            branch(4, Direction.EAST, 3);
            branch(6, Direction.SOUTH, 4);
            branch(6, Direction.WEST, 3);
            branch(8, Direction.EAST, 5);
            branch(8, Direction.NORTH, 4);
            branch(10, Direction.WEST, 4);
            branch(10, Direction.SOUTH, 3);
            branch(12, Direction.NORTH, 3);
            branch(12, Direction.EAST, 2);
            blob(base.above(14), 3.2, 2.0, 3.2);
            blob(base.above(16), 2.4, 1.8, 2.4);
            blob(base.above(18), 1.5, 1.2, 1.5);
            return true;
        }

        void branch(int y, Direction dir, int length) {
            BlockPos start = base.above(y).relative(dir);
            BlockPos end = base.above(y + 1).relative(dir, length);
            List<BlockPos> path = path(start, end);
            int placed = 0;
            for (BlockPos p : path) {
                if (!free(p)) {
                    break;
                }
                BlockState state = (placed < 2 ? ModTestTree.BRANCH.get() : ModTestTree.TWIG.get()).defaultBlockState();
                logs.put(p.immutable(), state);
                leaves.remove(p);
                placed++;
            }
            if (placed > 0) {
                blob(path.get(placed - 1).above(1), 2.6, 1.7, 2.6);
            }
        }

        /** Путь по соседним клеткам: сначала в сторону, потом вверх, чтобы ветка отходила от ствола по дуге. */
        static List<BlockPos> path(BlockPos start, BlockPos end) {
            List<BlockPos> result = new ArrayList<>();
            int x = start.getX(), y = start.getY(), z = start.getZ();
            result.add(new BlockPos(x, y, z));
            int guard = 0;
            while ((x != end.getX() || y != end.getY() || z != end.getZ()) && guard++ < 64) {
                if (x != end.getX()) {
                    x += Integer.signum(end.getX() - x);
                } else if (z != end.getZ()) {
                    z += Integer.signum(end.getZ() - z);
                } else {
                    y += Integer.signum(end.getY() - y);
                }
                result.add(new BlockPos(x, y, z));
            }
            return result;
        }

        boolean free(BlockPos p) {
            BlockState state = level.getBlockState(p);
            return state.isAir() || state.is(BlockTags.REPLACEABLE_BY_TREES) || state.is(BlockTags.LEAVES);
        }

        void leaf(BlockPos p) {
            if (logs.containsKey(p)) {
                return;
            }
            BlockState state = level.getBlockState(p);
            if (state.isAir() || state.is(BlockTags.REPLACEABLE_BY_TREES)) {
                leaves.add(p.immutable());
            }
        }

        void blob(BlockPos center, double rx, double ry, double rz) {
            int ix = Mth.ceil(rx), iy = Mth.ceil(ry), iz = Mth.ceil(rz);
            for (int dx = -ix; dx <= ix; dx++) {
                for (int dy = -iy; dy <= iy; dy++) {
                    for (int dz = -iz; dz <= iz; dz++) {
                        double d = sq(dx / rx) + sq(dy / ry) + sq(dz / rz);
                        if (d <= 1.0 && !(d > 0.7 && random.nextFloat() < 0.35)) {
                            leaf(center.offset(dx, dy, dz));
                        }
                    }
                }
            }
        }

        static double sq(double value) {
            return value * value;
        }

        void commit() {
            for (var entry : logs.entrySet()) {
                level.setBlock(entry.getKey(), entry.getValue(), Block.UPDATE_CLIENTS);
            }
            // расстояние листвы до ближайшего бревна, как у обычных деревьев
            Map<BlockPos, Integer> dist = new HashMap<>();
            ArrayDeque<BlockPos> queue = new ArrayDeque<>();
            for (BlockPos p : logs.keySet()) {
                dist.put(p, 0);
                queue.add(p);
            }
            while (!queue.isEmpty()) {
                BlockPos p = queue.poll();
                int d = dist.get(p);
                if (d >= 6) {
                    continue;
                }
                for (Direction dir : Direction.values()) {
                    BlockPos neighbor = p.relative(dir);
                    if (leaves.contains(neighbor) && !dist.containsKey(neighbor)) {
                        dist.put(neighbor, d + 1);
                        queue.add(neighbor);
                    }
                }
            }
            BlockState leafState = ModTestTree.LEAVES.get().defaultBlockState()
                    .setValue(LeavesBlock.PERSISTENT, false);
            for (BlockPos p : leaves) {
                Integer d = dist.get(p);
                if (d != null) {
                    level.setBlock(p, leafState.setValue(LeavesBlock.DISTANCE, d), Block.UPDATE_CLIENTS);
                }
            }
            // ветви соединяем в самом конце, когда уже стоят и ствол, и листва
            for (var entry : logs.entrySet()) {
                BlockState state = entry.getValue();
                if (state.getBlock() instanceof ThinLogBlock) {
                    BlockPos p = entry.getKey();
                    level.setBlock(p, ThinLogBlock.withConnections(level, p, state), Block.UPDATE_CLIENTS);
                }
            }
        }
    }
}
