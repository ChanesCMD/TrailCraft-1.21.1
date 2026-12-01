package io.github.ChanesCMD.trailcraft.client.gui;

import io.github.ChanesCMD.trailcraft.land.LandData;

/** Данные земель для GUI, пришедшие с сервера. */
public final class ClientLandData {
    public static LandData data = new LandData();

    public static void set(String json) {
        data = LandData.fromJson(json);
    }

    private ClientLandData() {}
}
