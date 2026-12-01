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

    private ClientLandMap() {}
}
