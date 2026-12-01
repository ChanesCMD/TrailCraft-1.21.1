package io.github.ChanesCMD.trailcraft.land;

public final class ChunkKey {
    public int x;
    public int z;

    public ChunkKey() {}

    public ChunkKey(int x, int z) {
        this.x = x;
        this.z = z;
    }

    public static ChunkKey of(int blockX, int blockZ) {
        return new ChunkKey(blockX >> 4, blockZ >> 4);
    }

    public boolean nextTo(ChunkKey other) {
        return Math.abs(x - other.x) + Math.abs(z - other.z) == 1;
    }

    @Override
    public boolean equals(Object o) {
        return o instanceof ChunkKey c && c.x == x && c.z == z;
    }

    @Override
    public int hashCode() {
        return 31 * x + z;
    }
}
