package io.github.ChanesCMD.trailcraft.land;

/**
 * Флаги с жёсткой вложенностью: комната разрешает только если разрешил приват, приват — если город,
 * город — если государство. Нижний уровень может только запретить, но не разрешить поверх запрета.
 *
 * Значения по умолчанию:
 * <pre>
 * флаг          гос-во  город  приват  комната
 * build         false   false  false   false
 * use           true    true   false   false
 * doors         true    true   false   false
 * containers    false   false  false   false
 * pvp           false   false  false   false
 * explosions    false   false  false   false
 * fire          false   false  false   false
 * fire-spread   false   false  false   false
 * mob-griefing  false   false  false   false
 * entry         true    true   true    false
 * item-pickup   true    true   false   false
 * item-drop     true    true   false   false
 * </pre>
 */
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
            value &= room.flags.getOrDefault(flag.id(), roomDefault(flag));
        }
        return value;
    }

    public static boolean stateDefault(LandFlag flag) {
        return switch (flag) {
            case USE, DOORS, ENTRY, ITEM_PICKUP, ITEM_DROP -> true;
            default -> false;
        };
    }

    public static boolean cityDefault(LandFlag flag) {
        return switch (flag) {
            case USE, DOORS, ENTRY, ITEM_PICKUP, ITEM_DROP -> true;
            default -> false;
        };
    }

    public static boolean claimDefault(LandFlag flag) {
        return flag == LandFlag.ENTRY;
    }

    public static boolean roomDefault(LandFlag flag) {
        return false;
    }

    private LandFlags() {}
}
