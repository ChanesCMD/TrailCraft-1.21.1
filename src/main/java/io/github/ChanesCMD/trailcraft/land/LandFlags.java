package io.github.ChanesCMD.trailcraft.land;

/** Флаги с жёсткой вложенностью: комната разрешает только если разрешил приват, приват — если город, город — если государство. */
public final class LandFlags {
    public static boolean allowed(LandData data, int x, int y, int z, LandFlag flag) {
        boolean value = true;
        State state = data.stateAtCell(LandCell.of(x, z));
        if (state != null) {
            value &= state.flags.getOrDefault(flag.id(), stateDefault(flag));
        }
        City city = data.cityAtChunk(x >> 4, z >> 4);
        if (city != null) {
            value &= city.flags.getOrDefault(flag.id(), cityDefault(flag));
        }
        Claim claim = data.claimAt(x, z);
        if (claim != null) {
            value &= claim.flags.getOrDefault(flag.id(), claimDefault(flag));
        }
        Room room = data.roomAt(x, y, z);
        if (room != null) {
            value &= room.flags.getOrDefault(flag.id(), false);
        }
        return value;
    }

    public static boolean stateDefault(LandFlag flag) {
        return switch (flag) {
            case USE, DOORS, CONTAINERS, ENTRY, ITEM_PICKUP, ITEM_DROP -> true;
            default -> false;
        };
    }

    public static boolean cityDefault(LandFlag flag) {
        return switch (flag) {
            case USE, DOORS, CONTAINERS, ENTRY, ITEM_PICKUP, ITEM_DROP -> true;
            default -> false;
        };
    }

    public static boolean claimDefault(LandFlag flag) {
        return switch (flag) {
            case ENTRY, ITEM_PICKUP, ITEM_DROP -> true;
            default -> false;
        };
    }

    private LandFlags() {}
}
