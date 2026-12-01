package io.github.ChanesCMD.trailcraft.land;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public final class Claim {
    public UUID id;
    public Map<String, Boolean> flags = new HashMap<>();
    public UUID owner;
    public UUID cityId;
    public int minX, maxX, minZ, maxZ;
    public Set<UUID> allowed = new HashSet<>();
    public long salePrice;
    public long rentPrice;
    public UUID renter;
    public long rentUntil;
    public long orphanSince;
    public long created;

    public Claim() {}

    public Claim(UUID id, UUID owner, UUID cityId, int minX, int maxX, int minZ, int maxZ, long created) {
        this.id = id;
        this.owner = owner;
        this.cityId = cityId;
        this.minX = minX;
        this.maxX = maxX;
        this.minZ = minZ;
        this.maxZ = maxZ;
        this.created = created;
    }

    public boolean contains(int x, int z) {
        return x >= minX && x <= maxX && z >= minZ && z <= maxZ;
    }
}
