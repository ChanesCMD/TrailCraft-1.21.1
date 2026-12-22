package io.github.ChanesCMD.trailcraft.mixin;

import io.github.ChanesCMD.trailcraft.water.Water;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.BiomeColors;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.world.level.ColorResolver;
import net.minecraft.world.level.biome.Biome;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Плавный цвет воды на границе море/река.
 *
 * <p>Ваниль усредняет цвет биома по квадрату {@code (2 * biomeBlendRadius + 1)^2} блоков вокруг позиции. При
 * стандартном радиусе 2 это всего 5×5 блоков, а у нас к тому же морская вода дополнительно осветлялась на 20%
 * (в FluidType моря), из-за чего граница реки и моря читалась ступенькой и тёмными пятнами.</p>
 *
 * <p>Здесь только для воды считаем средний цвет биома по более широкому окну и осветляем каждый «морской» кусок
 * биома (тег {@link Water#SALT_WATER}) ещё до усреднения. В результате обе стороны границы — и пресная, и морская
 * вода — получают один и тот же плавный цветовой градиент, потому что и ванильная вода (NeoForge), и наша морская
 * вода берут цвет через {@link BiomeColors#getAverageWaterColor}. Цвет биома постоянен внутри квартала 4×4 блока,
 * поэтому вместо обхода всех блоков окна достаточно обойти кварталы и взвесить их по площади пересечения.</p>
 */
@Mixin(ClientLevel.class)
public abstract class WaterColorMixin {
    @Inject(method = "calculateBlockTint", at = @At("HEAD"), cancellable = true)
    private void trailcraft$blendWaterColor(BlockPos pos, ColorResolver resolver, CallbackInfoReturnable<Integer> cir) {
        if (resolver != BiomeColors.WATER_COLOR_RESOLVER) {
            return;
        }
        ClientLevel level = (ClientLevel) (Object) this;
        int radius = Math.max(Water.WATER_BLEND_RADIUS, Minecraft.getInstance().options.biomeBlendRadius().get());
        int minX = pos.getX() - radius;
        int maxX = pos.getX() + radius;
        int minZ = pos.getZ() - radius;
        int maxZ = pos.getZ() + radius;
        int minQX = Math.floorDiv(minX, 4);
        int maxQX = Math.floorDiv(maxX, 4);
        int minQZ = Math.floorDiv(minZ, 4);
        int maxQZ = Math.floorDiv(maxZ, 4);
        BlockPos.MutableBlockPos sample = new BlockPos.MutableBlockPos();
        long sumR = 0, sumG = 0, sumB = 0, total = 0;
        for (int qx = minQX; qx <= maxQX; qx++) {
            int cellMinX = qx * 4;
            int overlapX = Math.min(maxX + 1, cellMinX + 4) - Math.max(minX, cellMinX);
            if (overlapX <= 0) {
                continue;
            }
            for (int qz = minQZ; qz <= maxQZ; qz++) {
                int cellMinZ = qz * 4;
                int overlapZ = Math.min(maxZ + 1, cellMinZ + 4) - Math.max(minZ, cellMinZ);
                if (overlapZ <= 0) {
                    continue;
                }
                sample.set(cellMinX, pos.getY(), cellMinZ);
                Holder<Biome> biome = level.getBiome(sample);
                int rgb = resolver.getColor(biome.value(), pos.getX(), pos.getZ());
                if (biome.is(Water.SALT_WATER)) {
                    rgb = Water.seaWaterColor(rgb) & 0xFFFFFF;
                }
                long weight = (long) overlapX * overlapZ;
                sumR += (rgb >> 16 & 0xFF) * weight;
                sumG += (rgb >> 8 & 0xFF) * weight;
                sumB += (rgb & 0xFF) * weight;
                total += weight;
            }
        }
        if (total > 0) {
            cir.setReturnValue((int) (sumR / total) << 16 | (int) (sumG / total) << 8 | (int) (sumB / total));
        }
    }
}
