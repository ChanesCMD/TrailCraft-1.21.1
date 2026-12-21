package io.github.ChanesCMD.trailcraft.land;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.Set;

/** Клейм городов и государств с карты (ПКМ по карте в FTB-стиле). */
public final class LandMapActions {
    private static final int ENCLAVE_MAX = 5;
    private static final int ENCLAVE_RANGE = 4;

    public static void handle(ServerPlayer player, LandActionPayload payload) {
        if (player.level().dimension() != Level.OVERWORLD) {
            notice(player, "commands.trailcraft.land.overworld_only", false);
            return;
        }
        boolean changed = false;
        if (payload.kind() == LandActionPayload.KIND_STATE) {
            changed = payload.claim()
                    ? claimState(player, payload.x(), payload.z())
                    : unclaimState(player, payload.x(), payload.z());
        } else if (payload.kind() == LandActionPayload.KIND_CITY) {
            changed = payload.claim()
                    ? claimCity(player, payload.x(), payload.z())
                    : unclaimCity(player, payload.x(), payload.z());
        }
        if (changed) {
            // Сразу обновляем границы и роли у всех: карта не должна ждать пятисекундной рассылки.
            LandMapSync.broadcast(player.server);
        }
    }

    private static boolean claimState(ServerPlayer player, int x, int z) {
        LandData data = LandData.get(player.serverLevel());
        State state = data.stateOf(player.getUUID());
        if (!isStateLeader(state, player)) {
            notice(player, "message.trailcraft.land.map.no_state_leader", false);
            return false;
        }
        LandCell cell = LandCell.of(x, z);
        if (data.stateAtCell(cell) != null) {
            notice(player, "message.trailcraft.land.map.state_busy", false);
            return false;
        }
        if (state.cells.stream().anyMatch(existing -> existing.nextTo(cell))) {
            return addStateCell(player, data, state, cell, "commands.trailcraft.land.state.claimed");
        }

        // Не впритык — значит анклав. Правила те же, что у /land state enclave.
        Set<LandCell> main = state.mainComponent();
        if (main.isEmpty()) {
            notice(player, "message.trailcraft.land.map.state_busy", false);
            return false;
        }
        for (State other : data.states) {
            if (other.touches(cell)) {
                notice(player, "commands.trailcraft.land.state.enclave_touch", false);
                return false;
            }
        }
        int distance = main.stream()
                .mapToInt(existing -> Math.max(Math.abs(existing.x - cell.x), Math.abs(existing.z - cell.z)))
                .min()
                .orElse(ENCLAVE_RANGE + 1);
        if (distance > ENCLAVE_RANGE) {
            notice(player, "commands.trailcraft.land.state.enclave_far", false);
            return false;
        }
        int enclaves = 0;
        for (Set<LandCell> component : state.components()) {
            if (!component.equals(main)) {
                enclaves++;
            }
        }
        if (enclaves >= ENCLAVE_MAX) {
            notice(player, "commands.trailcraft.land.state.enclave_limit", false);
            return false;
        }
        return addStateCell(player, data, state, cell, "commands.trailcraft.land.state.enclave_created");
    }

    private static boolean addStateCell(ServerPlayer player, LandData data, State state, LandCell cell,
                                        String successKey) {
        state.cells.add(cell);
        if (!state.validShape()) {
            state.cells.remove(cell);
            notice(player, "commands.trailcraft.land.state.enclave_rules", false);
            return false;
        }
        data.setDirty();
        notice(player, successKey, true);
        return true;
    }

    private static boolean unclaimState(ServerPlayer player, int x, int z) {
        LandData data = LandData.get(player.serverLevel());
        State state = data.stateOf(player.getUUID());
        if (!isStateLeader(state, player)) {
            notice(player, "message.trailcraft.land.map.no_state_leader", false);
            return false;
        }
        LandCell cell = LandCell.of(x, z);
        if (!state.cells.contains(cell)) {
            notice(player, "message.trailcraft.land.map.state_not_yours", false);
            return false;
        }
        if (state.cells.size() <= 1 || cell.equals(state.capital)) {
            notice(player, "message.trailcraft.land.map.state_capital", false);
            return false;
        }
        state.cells.remove(cell);
        if (!state.validShape()) {
            state.cells.add(cell);
            notice(player, "message.trailcraft.land.map.state_shape", false);
            return false;
        }
        data.setDirty();
        notice(player, "message.trailcraft.land.map.state_unclaimed", true);
        return true;
    }

    private static boolean claimCity(ServerPlayer player, int x, int z) {
        LandData data = LandData.get(player.serverLevel());
        ChunkKey chunk = ChunkKey.of(x, z);
        if (data.cityAtChunk(chunk.x, chunk.z) != null) {
            notice(player, "message.trailcraft.land.map.city_busy", false);
            return false;
        }
        State targetState = data.stateAtCell(LandCell.of(x, z));
        boolean anyRole = false, anyAdjacent = false, anyInState = false;
        for (City city : data.cities) {
            if (!isCityLeader(city, player)) {
                continue;
            }
            anyRole = true;
            if (city.chunks.stream().noneMatch(existing -> existing.nextTo(chunk))) {
                continue;
            }
            anyAdjacent = true;
            State state = data.stateById(city.stateId);
            if (state == null || targetState == null || !targetState.id.equals(state.id)) {
                continue;
            }
            anyInState = true;
            if (city.chunks.size() >= City.MAX_CHUNKS) {
                continue;
            }
            city.chunks.add(chunk);
            data.setDirty();
            notice(player, "message.trailcraft.land.map.city_claimed", true);
            return true;
        }
        if (!anyRole) {
            notice(player, "message.trailcraft.land.map.no_city_leader", false);
        } else if (!anyAdjacent) {
            notice(player, "message.trailcraft.land.map.city_not_adjacent", false);
        } else if (!anyInState) {
            notice(player, "message.trailcraft.land.map.city_outside_state", false);
        } else {
            notice(player, "message.trailcraft.land.map.city_limit", false);
        }
        return false;
    }

    private static boolean unclaimCity(ServerPlayer player, int x, int z) {
        LandData data = LandData.get(player.serverLevel());
        ChunkKey chunk = ChunkKey.of(x, z);
        City city = data.cityAtChunk(chunk.x, chunk.z);
        if (city == null || !isCityLeader(city, player)) {
            notice(player, "message.trailcraft.land.map.city_not_yours", false);
            return false;
        }
        if (city.chunks.size() <= 1) {
            notice(player, "message.trailcraft.land.map.city_last", false);
            return false;
        }
        city.chunks.remove(chunk);
        data.setDirty();
        notice(player, "message.trailcraft.land.map.city_unclaimed", true);
        return true;
    }

    private static boolean isStateLeader(State state, ServerPlayer player) {
        return state != null
                && (state.sovereign.equals(player.getUUID()) || state.deputies.contains(player.getUUID()));
    }

    private static boolean isCityLeader(City city, ServerPlayer player) {
        return city != null
                && (city.mayor.equals(player.getUUID()) || city.deputies.contains(player.getUUID()));
    }

    private static void notice(ServerPlayer player, String key, boolean success) {
        PacketDistributor.sendToPlayer(player, new LandNoticePayload(key, success));
    }

    private LandMapActions() {}
}
