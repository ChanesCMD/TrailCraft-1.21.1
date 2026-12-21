package io.github.ChanesCMD.trailcraft.land;

import io.github.ChanesCMD.trailcraft.TrailCraft;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/** Сервер → клиент: короткое сообщение поверх открытой карты (ключ перевода и успех/ошибка). */
public record LandNoticePayload(String key, boolean success) implements CustomPacketPayload {
    public static final Type<LandNoticePayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(TrailCraft.MODID, "land_notice"));
    public static final StreamCodec<ByteBuf, LandNoticePayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.STRING_UTF8, LandNoticePayload::key,
            ByteBufCodecs.BOOL, LandNoticePayload::success,
            LandNoticePayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
