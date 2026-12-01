package io.github.ChanesCMD.trailcraft.land;

import io.github.ChanesCMD.trailcraft.TrailCraft;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

/** Границы государств, городов и приватов для карты. kind: 0 — государство, 1 — город, 2 — приват. */
public record LandMapPayload(List<Area> areas) implements CustomPacketPayload {
    public record Area(int kind, int minX, int minZ, int maxX, int maxZ, String label, int color) {}

    public static final Type<LandMapPayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(TrailCraft.MODID, "land_map"));
    public static final StreamCodec<ByteBuf, LandMapPayload> STREAM_CODEC = new StreamCodec<>() {
        @Override
        public LandMapPayload decode(ByteBuf buf) {
            int count = buf.readInt();
            List<Area> areas = new ArrayList<>();
            for (int i = 0; i < count; i++) {
                int kind = buf.readByte();
                int minX = buf.readInt();
                int minZ = buf.readInt();
                int maxX = buf.readInt();
                int maxZ = buf.readInt();
                int labelLength = buf.readInt();
                byte[] labelBytes = new byte[labelLength];
                buf.readBytes(labelBytes);
                areas.add(new Area(kind, minX, minZ, maxX, maxZ,
                        new String(labelBytes, StandardCharsets.UTF_8), buf.readInt()));
            }
            return new LandMapPayload(areas);
        }

        @Override
        public void encode(ByteBuf buf, LandMapPayload payload) {
            buf.writeInt(payload.areas.size());
            for (Area area : payload.areas) {
                buf.writeByte(area.kind);
                buf.writeInt(area.minX);
                buf.writeInt(area.minZ);
                buf.writeInt(area.maxX);
                buf.writeInt(area.maxZ);
                byte[] labelBytes = area.label.getBytes(StandardCharsets.UTF_8);
                buf.writeInt(labelBytes.length);
                buf.writeBytes(labelBytes);
                buf.writeInt(area.color);
            }
        }
    };

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
