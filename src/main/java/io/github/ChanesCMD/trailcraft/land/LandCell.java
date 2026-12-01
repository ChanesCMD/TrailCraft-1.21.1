package io.github.ChanesCMD.trailcraft.land;

/** Одна клетка государства на сетке HX/HZ (9×9 чанков, 144×144 блока). */
public final class LandCell {
    public static final int SIZE = 9 * 16;
    public int x;
    public int z;

    public LandCell() {}

    public LandCell(int x, int z) {
        this.x = x;
        this.z = z;
    }

    public static LandCell of(int blockX, int blockZ) {
        return new LandCell(Math.floorDiv(blockX, SIZE), Math.floorDiv(blockZ, SIZE));
    }

    public boolean nextTo(LandCell other) {
        return Math.abs(x - other.x) + Math.abs(z - other.z) == 1;
    }

    @Override
    public boolean equals(Object o) {
        return o instanceof LandCell c && c.x == x && c.z == z;
    }

    @Override
    public int hashCode() {
        return 31 * x + z;
    }
}
