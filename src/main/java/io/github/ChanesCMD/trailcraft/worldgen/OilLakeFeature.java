package io.github.ChanesCMD.trailcraft.worldgen;

import com.mojang.serialization.Codec;
import io.github.ChanesCMD.trailcraft.init.ModFluids;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.LakeFeature;
import net.minecraft.world.level.material.FluidState;

/** Нефтяное озеро; в 10% случаев из него до поверхности пробивается нефтяной фонтан. */
public class OilLakeFeature extends LakeFeature {
    private static final float FOUNTAIN_CHANCE = 0.1F;

    public OilLakeFeature(Codec<LakeFeature.Configuration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<LakeFeature.Configuration> context) {
        boolean placed = super.place(context);
        if (placed && context.random().nextFloat() < FOUNTAIN_CHANCE) {
            fountain(context);
        }
        return placed;
    }

    private static void fountain(FeaturePlaceContext<LakeFeature.Configuration> context) {
        WorldGenLevel level = context.level();
        BlockPos origin = context.origin();
        // Ищем верхнюю нефть в озере — она может быть чуть выше или ниже центра.
        for (int dy = 24; dy >= -24; dy--) {
            for (int dx = -8; dx <= 8; dx++) {
                for (int dz = -8; dz <= 8; dz++) {
                    BlockPos pos = origin.offset(dx, dy, dz);
                    FluidState fluid = level.getFluidState(pos);
                    if (!fluid.getType().isSame(ModFluids.OIL.source.get())
                            && !fluid.getType().isSame(ModFluids.OIL.flowing.get())) {
                        continue;
                    }
                    int surface = level.getHeight(Heightmap.Types.WORLD_SURFACE, pos.getX(), pos.getZ());
                    if (surface <= pos.getY() + 1) {
                        return;
                    }
                    for (int y = pos.getY() + 1; y < surface; y++) {
                        level.setBlock(new BlockPos(pos.getX(), y, pos.getZ()),
                                ModFluids.OIL.block.get().defaultBlockState(), 3);
                    }
                    return;
                }
            }
        }
    }
}
