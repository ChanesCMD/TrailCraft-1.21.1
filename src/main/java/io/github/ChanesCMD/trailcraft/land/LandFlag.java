package io.github.ChanesCMD.trailcraft.land;

public enum LandFlag {
    BUILD("build", true),
    USE("use", true),
    DOORS("doors", true),
    CONTAINERS("containers", true),
    PVP("pvp", true),
    EXPLOSIONS("explosions", false),
    FIRE("fire", false),
    FIRE_SPREAD("fire-spread", false),
    MOB_GRIEFING("mob-griefing", false),
    ENTRY("entry", true),
    ITEM_PICKUP("item-pickup", true),
    ITEM_DROP("item-drop", true);

    private final String id;
    private final boolean overridable;

    LandFlag(String id, boolean overridable) {
        this.id = id;
        this.overridable = overridable;
    }

    public String id() {
        return id;
    }

    /** Может ли нижний уровень включить флаг, если верхний его запретил. */
    public boolean overridable() {
        return overridable;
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
