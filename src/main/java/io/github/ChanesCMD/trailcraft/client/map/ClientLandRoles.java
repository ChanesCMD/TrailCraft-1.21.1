package io.github.ChanesCMD.trailcraft.client.map;

import io.github.ChanesCMD.trailcraft.land.LandRolePayload;

import java.util.Set;

/** Роли игрока для клейма с карты, присланные сервером. */
public final class ClientLandRoles {
    private static String stateId = "";
    private static Set<String> cityIds = Set.of();

    public static void set(LandRolePayload payload) {
        stateId = payload.stateId();
        cityIds = Set.copyOf(payload.cityIds());
    }

    public static String stateId() {
        return stateId;
    }

    public static boolean canClaimState() {
        return !stateId.isEmpty();
    }

    public static boolean isStateLeader(String id) {
        return !stateId.isEmpty() && stateId.equals(id);
    }

    public static boolean hasCityRole() {
        return !cityIds.isEmpty();
    }

    public static boolean isCityLeader(String id) {
        return cityIds.contains(id);
    }

    private ClientLandRoles() {}
}
