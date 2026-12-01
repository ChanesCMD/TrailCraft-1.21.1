package io.github.ChanesCMD.trailcraft.land;

import io.github.ChanesCMD.trailcraft.TrailCraft;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/** Сервер просит клиент открыть окно управления землями. */
public record OpenLandPayload() implements CustomPacketPayload {
    public static final Type<OpenLandPayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(TrailCraft.MODID, "open_land"));
    public static final StreamCodec<ByteBuf, OpenLandPayload> STREAM_CODEC =
            StreamCodec.unit(new OpenLandPayload());

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
