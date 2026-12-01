package io.github.ChanesCMD.trailcraft.land;

/**
 * Флаги делятся на две группы:
 * <ul>
 *   <li><b>Переопределяемые</b> — build, use, doors, containers, pvp, entry, item-pickup, item-drop:
 *       нижний уровень может включить флаг даже если верхний его запретил.</li>
 *   <li><b>Строгие</b> — explosions, fire, fire-spread, mob-griefing:
 *       если запрещено в государстве, ниже включить нельзя; разрешение должно быть на всех уровнях.</li>
 * </ul>
 *
 * Значения по умолчанию:
 * <pre>
 * флаг          гос-во  город  приват  комната
 * build         false   false  false   false
 * use           true    true   false   false
 * doors         true    true   false   false
 * containers    false   false  false   false
 * pvp           true    false  false   false
 * explosions    false   false  false   false
 * fire          false   false  false   false
 * fire-spread   false   false  false   false
 * mob-griefing  false   false  false   false
 * entry         true    true   true    true
 * item-pickup   true    true   false   false
 * item-drop     true    true   false   false
 * </pre>
 */
public final class LandFlags {
    public static boolean allowed(LandData data, int x, int y, int z, LandFlag flag) {
        State state = data.stateAtCell(LandCell.of(x, z));
        City city = data.cityAtChunk(x >> 4, z >> 4);
        Claim claim = data.claimAt(x, z);
        Room room = data.roomAt(x, y, z);

        if (flag.overridable()) {
            // Нижний слой перекрывает верхний; явный true в привате/комнате включает флаг.
            boolean value = true;
            boolean found = false;
            if (state != null) {
                value = state.flags.getOrDefault(flag.id(), stateDefault(flag));
                found = true;
            }
            if (city != null) {
                value = city.flags.getOrDefault(flag.id(), cityDefault(flag));
                found = true;
            }
            if (claim != null) {
                value = claim.flags.getOrDefault(flag.id(), claimDefault(flag));
                found = true;
            }
            if (room != null) {
                value = room.flags.getOrDefault(flag.id(), roomDefault(flag));
                found = true;
            }
            return !found || value;
        }

        // Строгие флаги: запрет на любом уровне нельзя обойти ниже.
        boolean value = true;
        if (state != null) {
            value &= state.flags.getOrDefault(flag.id(), stateDefault(flag));
        }
        if (city != null) {
            value &= city.flags.getOrDefault(flag.id(), cityDefault(flag));
        }
        if (claim != null) {
            value &= claim.flags.getOrDefault(flag.id(), claimDefault(flag));
        }
        if (room != null) {
            value &= room.flags.getOrDefault(flag.id(), roomDefault(flag));
        }
        return value;
    }

    public static boolean stateDefault(LandFlag flag) {
        return switch (flag) {
            case USE, DOORS, PVP, ENTRY, ITEM_PICKUP, ITEM_DROP -> true;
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
        return flag == LandFlag.ENTRY;
    }

    private LandFlags() {}
}
