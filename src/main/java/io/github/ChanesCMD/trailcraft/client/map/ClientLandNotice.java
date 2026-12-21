package io.github.ChanesCMD.trailcraft.client.map;

import io.github.ChanesCMD.trailcraft.land.LandNoticePayload;
import net.minecraft.Util;

/** Последнее сообщение о клейме с карты; показывается поверх открытой карты несколько секунд. */
public final class ClientLandNotice {
    private static final long SHOW_MS = 3500;
    private static String key = "";
    private static boolean success;
    private static long until;

    public static void show(LandNoticePayload payload) {
        key = payload.key();
        success = payload.success();
        until = Util.getMillis() + SHOW_MS;
    }

    public static boolean visible() {
        return !key.isEmpty() && Util.getMillis() < until;
    }

    public static String key() {
        return key;
    }

    public static boolean success() {
        return success;
    }

    private ClientLandNotice() {}
}
