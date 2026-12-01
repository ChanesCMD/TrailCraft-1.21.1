package io.github.ChanesCMD.trailcraft.land;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public final class State {
    public UUID id;
    public Map<String, Boolean> flags = new HashMap<>();
    public String name;
    public UUID sovereign;
    public String membership = "closed"; // closed / open / apply
    public Set<UUID> members = new HashSet<>();
    public Set<LandCell> cells = new HashSet<>();
    public long created;

    public State() {}

    public State(UUID id, String name, UUID sovereign, long created) {
        this.id = id;
        this.name = name;
        this.sovereign = sovereign;
        this.created = created;
        this.members.add(sovereign);
    }
}
