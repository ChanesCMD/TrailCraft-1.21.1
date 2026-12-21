package io.github.ChanesCMD.trailcraft.water;

import io.github.ChanesCMD.trailcraft.TrailCraft;
import io.github.ChanesCMD.trailcraft.init.ModAttachments;
import io.github.ChanesCMD.trailcraft.init.ModFluids;
import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.level.ChunkEvent;

/**
 * Вода в морских биомах (#trailcraft:salt_water) при загрузке чанка один раз превращается в морскую
 * (trailcraft:sea_water). Это делается уже после генерации, поэтому ванильные особенности (водоросли, лёд, постройки
 * на дне) остаются как были, а вода вокруг них становится морской. Флаг вложения не даёт переделывать чанк снова:
 * воду, поставленную игроком потом, конвертер не трогает.
 */
@EventBusSubscriber(modid = TrailCraft.MODID)
public final class SeaWaterEvents {
    @SubscribeEvent
    public static void onChunkLoad(ChunkEvent.Load event) {
        if (!(event.getLevel() instanceof ServerLevel)) {
            return;
        }
        ChunkAccess chunk = event.getChunk();
        if (chunk.getData(ModAttachments.SEA_WATER_DONE)) {
            return;
        }
        // Ставим флаг до конвертации: защита водорослей должна видеть, что чанк уже морской, даже если
        // предметы попытаются выпасть прямо во время замены воды.
        chunk.setData(ModAttachments.SEA_WATER_DONE, true);
        boolean changed = convert(chunk);
        if (changed) {
            chunk.setUnsaved(true);
        }
    }

    /** Заменяет ванильную воду на морскую только в столбцах морских биомов; true — что-то заменено. */
    private static boolean convert(ChunkAccess chunk) {
        BlockState seaWater = ModFluids.SEA_WATER.block.get().defaultBlockState();
        LevelChunkSection[] sections = chunk.getSections();
        ChunkPos pos = chunk.getPos();
        int quartX = pos.x << 2, quartZ = pos.z << 2;
        boolean changed = false;
        for (int index = 0; index < sections.length; index++) {
            LevelChunkSection section = sections[index];
            if (section == null || section.hasOnlyAir()
                    || !section.maybeHas(state -> state.is(Blocks.WATER))) {
                continue;
            }
            int quartY = chunk.getSectionYFromSectionIndex(index) << 2;
            boolean[][][] salt = new boolean[4][4][4];
            boolean anySalt = false;
            for (int qy = 0; qy < 4; qy++) {
                for (int qz = 0; qz < 4; qz++) {
                    for (int qx = 0; qx < 4; qx++) {
                        Holder<Biome> biome = chunk.getNoiseBiome(quartX + qx, quartY + qy, quartZ + qz);
                        boolean isSalt = biome.is(Water.SALT_WATER);
                        salt[qy][qz][qx] = isSalt;
                        anySalt |= isSalt;
                    }
                }
            }
            if (!anySalt) {
                continue;
            }
            for (int y = 0; y < 16; y++) {
                for (int z = 0; z < 16; z++) {
                    for (int x = 0; x < 16; x++) {
                        if (!salt[y >> 2][z >> 2][x >> 2]) {
                            continue;
                        }
                        BlockState state = section.getBlockState(x, y, z);
                        if (!state.is(Blocks.WATER)) {
                            continue;
                        }
                        section.setBlockState(x, y, z,
                                seaWater.setValue(LiquidBlock.LEVEL, state.getValue(LiquidBlock.LEVEL)));
                        changed = true;
                    }
                }
            }
        }
        return changed;
    }

    private SeaWaterEvents() {}
}
