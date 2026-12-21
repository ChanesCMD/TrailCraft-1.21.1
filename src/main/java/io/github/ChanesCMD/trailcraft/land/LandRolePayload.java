package io.github.ChanesCMD.trailcraft.land;

import io.github.ChanesCMD.trailcraft.TrailCraft;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

import java.util.List;

/** Сервер → клиент: где игрок может приватить с карты — его государство (государь/зам) и города (мэр/зам). */
public record LandRolePayload(String stateId, List<String> cityIds) implements CustomPacketPayload {
    public static final Type<LandRolePayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(TrailCraft.MODID, "land_roles"));
    public static final StreamCodec<ByteBuf, LandRolePayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.STRING_UTF8, LandRolePayload::stateId,
            ByteBufCodecs.STRING_UTF8.apply(ByteBufCodecs.list()), LandRolePayload::cityIds,
            LandRolePayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
