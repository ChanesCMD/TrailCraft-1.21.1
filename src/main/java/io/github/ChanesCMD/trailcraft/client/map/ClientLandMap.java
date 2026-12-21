package io.github.ChanesCMD.trailcraft.client.map;

import io.github.ChanesCMD.trailcraft.land.LandMapPayload;

import java.util.List;

/** Последние границы, присланные сервером. */
public final class ClientLandMap {
    private static List<LandMapPayload.Area> areas = List.of();

    public static void set(LandMapPayload payload) {
        areas = payload.areas();
    }

    public static List<LandMapPayload.Area> areas() {
        return areas;
    }

    /** Область данного вида под точкой или null. */
    public static LandMapPayload.Area areaAt(int kind, int x, int z) {
        for (LandMapPayload.Area area : areas) {
            if (area.kind() == kind && x >= area.minX() && x <= area.maxX()
                    && z >= area.minZ() && z <= area.maxZ()) {
                return area;
            }
        }
        return null;
    }

    private ClientLandMap() {}
}
