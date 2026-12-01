package io.github.ChanesCMD.trailcraft.client.map;

import io.github.ChanesCMD.trailcraft.land.WandStatePayload;
import net.minecraft.core.BlockPos;

import java.util.List;

/** Последнее выделение жезла, присланное сервером. */
public final class ClientWandState {
    public static boolean hasFirst;
    public static BlockPos first;
    public static boolean hasSecond;
    public static BlockPos second;
    public static boolean claimValid;
    public static boolean roomValid;
    public static List<WandStatePayload.RoomBox> rooms = List.of();

    public static void set(WandStatePayload payload) {
        hasFirst = payload.hasFirst();
        first = hasFirst ? new BlockPos(payload.fx(), payload.fy(), payload.fz()) : null;
        hasSecond = payload.hasSecond();
        second = hasSecond ? new BlockPos(payload.sx(), payload.sy(), payload.sz()) : null;
        claimValid = payload.claimValid();
        roomValid = payload.roomValid();
        rooms = payload.rooms();
    }

    private ClientWandState() {}
}
