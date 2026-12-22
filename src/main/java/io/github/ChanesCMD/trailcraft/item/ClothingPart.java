package io.github.ChanesCMD.trailcraft.item;

/** Одежда, которая занимает один из четырёх слотов «Тепло» и привязана к зоне тела. */
public interface ClothingPart {
    /** 0 — голова, 1 — торс и руки, 2 — ноги, 3 — ступни. */
    int part();
}
