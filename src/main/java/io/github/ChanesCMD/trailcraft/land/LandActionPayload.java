package io.github.ChanesCMD.trailcraft.land;

import io.github.ChanesCMD.trailcraft.TrailCraft;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/** Клиент → сервер: приватить или отозвать городской чанк / клетку государства в точке карты. */
public record LandActionPayload(int kind, boolean claim, int x, int z) implements CustomPacketPayload {
    public static final int KIND_STATE = LandMapPayload.KIND_STATE;
    public static final int KIND_CITY = LandMapPayload.KIND_CITY;

    public static final Type<LandActionPayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(TrailCraft.MODID, "land_action"));
    public static final StreamCodec<ByteBuf, LandActionPayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, LandActionPayload::kind,
            ByteBufCodecs.BOOL, LandActionPayload::claim,
            ByteBufCodecs.VAR_INT, LandActionPayload::x,
            ByteBufCodecs.VAR_INT, LandActionPayload::z,
            LandActionPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
