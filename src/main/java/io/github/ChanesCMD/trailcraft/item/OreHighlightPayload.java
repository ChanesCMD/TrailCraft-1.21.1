package io.github.ChanesCMD.trailcraft.item;

import io.github.ChanesCMD.trailcraft.TrailCraft;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

import java.util.List;

/**
 * Сервер → игроку: блоки руды, которые стальной геологический молоток подсвечивает на экране.
 * positions и drops — пары «блок → что с него выпадет»; ticks — сколько тиков показывать.
 */
public record OreHighlightPayload(List<BlockPos> positions, List<ItemStack> drops, int ticks) implements CustomPacketPayload {
    /** Больше меток не шлём: даже густая жила в радиусе 14 столько не даёт. */
    public static final int MAX = 256;
    public static final Type<OreHighlightPayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(TrailCraft.MODID, "ore_highlights"));
    public static final StreamCodec<RegistryFriendlyByteBuf, OreHighlightPayload> STREAM_CODEC = StreamCodec.composite(
            BlockPos.STREAM_CODEC.apply(ByteBufCodecs.list(MAX)), OreHighlightPayload::positions,
            ItemStack.OPTIONAL_STREAM_CODEC.apply(ByteBufCodecs.list(MAX)), OreHighlightPayload::drops,
            ByteBufCodecs.VAR_INT, OreHighlightPayload::ticks,
            OreHighlightPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
