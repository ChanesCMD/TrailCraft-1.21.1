package io.github.ChanesCMD.trailcraft.land;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public final class City {
    /** Больше этого числа чанков город не расширяется. */
    public static final int MAX_CHUNKS = 36;
    public UUID id;
    public Map<String, Boolean> flags = new HashMap<>();
    public UUID stateId;
    public String name;
    public UUID mayor;
    public Set<UUID> deputies = new HashSet<>();
    public Set<UUID> builders = new HashSet<>();
    public Set<UUID> residents = new HashSet<>();
    public Set<ChunkKey> chunks = new HashSet<>();
    public long created;

    public City() {}

    public City(UUID id, UUID stateId, String name, UUID mayor, long created) {
        this.id = id;
        this.stateId = stateId;
        this.name = name;
        this.mayor = mayor;
        this.created = created;
        this.residents.add(mayor);
    }
}
