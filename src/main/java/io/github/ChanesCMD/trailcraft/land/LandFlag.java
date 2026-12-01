package io.github.ChanesCMD.trailcraft.land;

public enum LandFlag {
    BUILD("build"),
    USE("use"),
    DOORS("doors"),
    CONTAINERS("containers"),
    PVP("pvp"),
    EXPLOSIONS("explosions"),
    FIRE("fire"),
    FIRE_SPREAD("fire-spread"),
    MOB_GRIEFING("mob-griefing"),
    ENTRY("entry"),
    ITEM_PICKUP("item-pickup"),
    ITEM_DROP("item-drop");

    private final String id;

    LandFlag(String id) {
        this.id = id;
    }

    public String id() {
        return id;
    }

    public static LandFlag byId(String id) {
        for (LandFlag flag : values()) {
            if (flag.id.equalsIgnoreCase(id)) {
                return flag;
            }
        }
        return null;
    }
}
