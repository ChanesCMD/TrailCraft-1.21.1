package io.github.ChanesCMD.trailcraft.land;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public final class Room {
    public UUID id;
    public Map<String, Boolean> flags = new HashMap<>();
    public UUID claimId;
    public String name;
    public int minX, maxX, minY, maxY, minZ, maxZ;
    public Set<UUID> allowed = new HashSet<>();
    public long created;

    public Room() {}

    public Room(UUID id, UUID claimId, String name, int minX, int maxX, int minY, int maxY,
                int minZ, int maxZ, long created) {
        this.id = id;
        this.claimId = claimId;
        this.name = name;
        this.minX = minX;
        this.maxX = maxX;
        this.minY = minY;
        this.maxY = maxY;
        this.minZ = minZ;
        this.maxZ = maxZ;
        this.created = created;
    }

    public boolean contains(int x, int y, int z) {
        return x >= minX && x <= maxX && y >= minY && y <= maxY && z >= minZ && z <= maxZ;
    }
}
