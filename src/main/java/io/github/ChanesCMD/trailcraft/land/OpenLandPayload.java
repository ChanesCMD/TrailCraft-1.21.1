package io.github.ChanesCMD.trailcraft.land;

import io.github.ChanesCMD.trailcraft.TrailCraft;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;

import java.nio.charset.StandardCharsets;

/** Данные земель и просьба открыть окно. */
public record OpenLandPayload(String json, String tab, String claimId) implements CustomPacketPayload {
    public static void send(ServerPlayer player, String tab, String claimId) {
        player.connection.send(new OpenLandPayload(
                LandData.toJson(LandData.get(player.serverLevel())), tab == null ? "" : tab,
                claimId == null ? "" : claimId));
    }

    public static final Type<OpenLandPayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(TrailCraft.MODID, "open_land"));
    public static final StreamCodec<ByteBuf, OpenLandPayload> STREAM_CODEC = new StreamCodec<>() {
        @Override
        public OpenLandPayload decode(ByteBuf buf) {
            return new OpenLandPayload(read(buf), read(buf), read(buf));
        }

        @Override
        public void encode(ByteBuf buf, OpenLandPayload payload) {
            write(buf, payload.json);
            write(buf, payload.tab);
            write(buf, payload.claimId);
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
