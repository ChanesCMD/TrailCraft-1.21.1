package io.github.ChanesCMD.trailcraft.land;

import io.github.ChanesCMD.trailcraft.TrailCraft;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

import java.util.ArrayList;
import java.util.List;

/** Состояние выделения жезлом: две точки, можно ли создать приват/комнату и существующие комнаты. */
public record WandStatePayload(boolean hasFirst, int fx, int fy, int fz,
                               boolean hasSecond, int sx, int sy, int sz,
                               boolean claimValid, boolean roomValid,
                               List<RoomBox> rooms) implements CustomPacketPayload {
    public record RoomBox(int minX, int minY, int minZ, int maxX, int maxY, int maxZ) {}

    public static final Type<WandStatePayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(TrailCraft.MODID, "wand_state"));
    public static final StreamCodec<ByteBuf, WandStatePayload> STREAM_CODEC = new StreamCodec<>() {
        @Override
        public WandStatePayload decode(ByteBuf buf) {
            boolean first = buf.readBoolean();
            int fx = buf.readInt(), fy = buf.readInt(), fz = buf.readInt();
            boolean second = buf.readBoolean();
            int sx = buf.readInt(), sy = buf.readInt(), sz = buf.readInt();
            boolean claimValid = buf.readBoolean();
            boolean roomValid = buf.readBoolean();
            int count = buf.readInt();
            List<RoomBox> rooms = new ArrayList<>();
            for (int i = 0; i < count; i++) {
                rooms.add(new RoomBox(buf.readInt(), buf.readInt(), buf.readInt(),
                        buf.readInt(), buf.readInt(), buf.readInt()));
            }
            return new WandStatePayload(first, fx, fy, fz, second, sx, sy, sz, claimValid, roomValid, rooms);
        }

        @Override
        public void encode(ByteBuf buf, WandStatePayload payload) {
            buf.writeBoolean(payload.hasFirst);
            buf.writeInt(payload.fx);
            buf.writeInt(payload.fy);
            buf.writeInt(payload.fz);
            buf.writeBoolean(payload.hasSecond);
            buf.writeInt(payload.sx);
            buf.writeInt(payload.sy);
            buf.writeInt(payload.sz);
            buf.writeBoolean(payload.claimValid);
            buf.writeBoolean(payload.roomValid);
            buf.writeInt(payload.rooms.size());
            for (RoomBox room : payload.rooms) {
                buf.writeInt(room.minX);
                buf.writeInt(room.minY);
                buf.writeInt(room.minZ);
                buf.writeInt(room.maxX);
                buf.writeInt(room.maxY);
                buf.writeInt(room.maxZ);
            }
        }
    };

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
