package io.github.ChanesCMD.trailcraft.land;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/** Все государства, города, личные приваты и комнаты одного мира. */
public final class LandData extends SavedData {
    private static final Gson GSON = new GsonBuilder().create();
    private static final String ID = "trailcraft_land";

    public List<State> states = new ArrayList<>();
    public List<City> cities = new ArrayList<>();
    public List<Claim> claims = new ArrayList<>();
    public List<Room> rooms = new ArrayList<>();

    public static LandData get(ServerLevel level) {
        ServerLevel overworld = level.getServer().overworld();
        return overworld.getDataStorage().computeIfAbsent(
                new SavedData.Factory<>(LandData::new, LandData::load), ID);
    }

    public static String toJson(LandData data) {
        return GSON.toJson(data);
    }

    public static LandData fromJson(String json) {
        try {
            LandData data = GSON.fromJson(json, LandData.class);
            return data == null ? new LandData() : data;
        } catch (Exception e) {
            return new LandData();
        }
    }

    private static LandData load(CompoundTag tag, HolderLookup.Provider registries) {
        String json = tag.getString("json");
        if (json.isEmpty()) {
            return new LandData();
        }
        LandData data = GSON.fromJson(json, LandData.class);
        return data == null ? new LandData() : data;
    }

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
        tag.putString("json", GSON.toJson(this));
        return tag;
    }

    public State stateOf(UUID player) {
        for (State state : states) {
            if (state.members.contains(player)) {
                return state;
            }
        }
        return null;
    }

    public State stateById(UUID id) {
        for (State state : states) {
            if (state.id.equals(id)) {
                return state;
            }
        }
        return null;
    }

    public State stateByName(String name) {
        for (State state : states) {
            if (state.name.equalsIgnoreCase(name)) {
                return state;
            }
        }
        return null;
    }

    public City cityOf(UUID id) {
        for (City city : cities) {
            if (city.id.equals(id)) {
                return city;
            }
        }
        return null;
    }

    public City cityAtChunk(int chunkX, int chunkZ) {
        for (City city : cities) {
            for (ChunkKey key : city.chunks) {
                if (key.x == chunkX && key.z == chunkZ) {
                    return city;
                }
            }
        }
        return null;
    }

    public State stateAtCell(LandCell cell) {
        for (State state : states) {
            if (state.cells.contains(cell)) {
                return state;
            }
        }
        return null;
    }

    public Claim claimAt(int x, int z) {
        for (Claim claim : claims) {
            if (claim.contains(x, z)) {
                return claim;
            }
        }
        return null;
    }

    public Room roomAt(int x, int y, int z) {
        for (Room room : rooms) {
            if (room.contains(x, y, z)) {
                return room;
            }
        }
        return null;
    }

    public List<Claim> claimsOf(UUID owner) {
        List<Claim> result = new ArrayList<>();
        for (Claim claim : claims) {
            if (claim.owner.equals(owner)) {
                result.add(claim);
            }
        }
        return result;
    }

    public List<Room> roomsOf(UUID claimId) {
        List<Room> result = new ArrayList<>();
        for (Room room : rooms) {
            if (room.claimId.equals(claimId)) {
                result.add(room);
            }
        }
        return result;
    }

    public Claim claimById(UUID id) {
        for (Claim claim : claims) {
            if (claim.id.equals(id)) {
                return claim;
            }
        }
        return null;
    }

    public Room roomById(UUID id) {
        for (Room room : rooms) {
            if (room.id.equals(id)) {
                return room;
            }
        }
        return null;
    }
}
