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
    public static final int KIND_STATE = 0, KIND_CITY = 1, KIND_CLAIM = 2;

    /** group — UUID объекта, чтобы одинаковые имена в разных местах не сливались. */
    public record Area(int kind, int minX, int minZ, int maxX, int maxZ, String label, int color,
                       String group, boolean enclave) {}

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
                String label = read(buf);
                int color = buf.readInt();
                String group = read(buf);
                boolean enclave = buf.readBoolean();
                areas.add(new Area(kind, minX, minZ, maxX, maxZ, label, color, group, enclave));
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
                write(buf, area.label);
                buf.writeInt(area.color);
                write(buf, area.group);
                buf.writeBoolean(area.enclave);
            }
        }

        private static String read(ByteBuf buf) {
            byte[] bytes = new byte[buf.readInt()];
            buf.readBytes(bytes);
            return new String(bytes, StandardCharsets.UTF_8);
        }

        private static void write(ByteBuf buf, String value) {
            byte[] bytes = value.getBytes(StandardCharsets.UTF_8);
            buf.writeInt(bytes.length);
            buf.writeBytes(bytes);
        }
    };

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
