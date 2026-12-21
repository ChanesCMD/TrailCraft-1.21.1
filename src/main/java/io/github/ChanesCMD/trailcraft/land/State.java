package io.github.ChanesCMD.trailcraft.land;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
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
    public Set<UUID> deputies = new HashSet<>();
    public Set<LandCell> cells = new HashSet<>();
    public LandCell capital;
    public long created;

    public State() {}

    public State(UUID id, String name, UUID sovereign, long created) {
        this.id = id;
        this.name = name;
        this.sovereign = sovereign;
        this.created = created;
        this.members.add(sovereign);
    }

    /** Касается ли клетка государства клетки cell (по стороне или углу). */
    public boolean touches(LandCell cell) {
        for (LandCell existing : cells) {
            int dx = Math.abs(existing.x - cell.x);
            int dz = Math.abs(existing.z - cell.z);
            if (Math.max(dx, dz) <= 1) {
                return true;
            }
        }
        return false;
    }

    /** Главная связанная часть: от столицы, иначе от первой клетки. */
    public Set<LandCell> mainComponent() {
        LandCell start = capital != null && cells.contains(capital) ? capital : cells.stream().findFirst().orElse(null);
        if (start == null) {
            return Set.of();
        }
        Set<LandCell> result = new HashSet<>();
        ArrayDeque<LandCell> queue = new ArrayDeque<>();
        queue.add(start);
        result.add(start);
        while (!queue.isEmpty()) {
            LandCell cell = queue.poll();
            for (LandCell next : cells) {
                if (!result.contains(next) && cell.nextTo(next)) {
                    result.add(next);
                    queue.add(next);
                }
            }
        }
        return result;
    }

    public List<Set<LandCell>> components() {
        List<Set<LandCell>> result = new ArrayList<>();
        Set<LandCell> seen = new HashSet<>();
        for (LandCell start : cells) {
            if (!seen.add(start)) {
                continue;
            }
            Set<LandCell> component = new HashSet<>();
            ArrayDeque<LandCell> queue = new ArrayDeque<>();
            queue.add(start);
            while (!queue.isEmpty()) {
                LandCell cell = queue.poll();
                component.add(cell);
                for (LandCell next : cells) {
                    if (!seen.contains(next) && cell.nextTo(next)) {
                        seen.add(next);
                        queue.add(next);
                    }
                }
            }
            result.add(component);
        }
        return result;
    }

    /** Основная часть плюс до 5 анклавов ровно по одной клетке. */
    public boolean validShape() {
        Set<LandCell> main = mainComponent();
        if (main.isEmpty()) {
            return false;
        }
        int enclaves = 0;
        for (Set<LandCell> component : components()) {
            if (component.equals(main)) {
                continue;
            }
            if (component.size() != 1) {
                return false;
            }
            enclaves++;
        }
        return enclaves <= 5;
    }
}
