package io.github.ChanesCMD.trailcraft.client.map;

import com.mojang.math.Axis;
import io.github.ChanesCMD.trailcraft.land.LandMapPayload;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.util.Mth;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** Границы и подписи государств/городов/приватов поверх карты. */
public final class ClientLandOverlay {
    public static void draw(GuiGraphics g, int x, int y, int w, int h, double centerX, double centerZ,
                            float zoom, float rotation, float alpha, boolean labels) {
        if (ClientLandMap.areas().isEmpty()) {
            return;
        }
        int cx = (int) Math.floor(centerX);
        int cz = (int) Math.floor(centerZ);
        int thickness = Math.max(1, Math.round(1f / zoom));

        // Соседние клетки/чанки одного государства или города объединяются в один контур.
        Map<String, List<LandMapPayload.Area>> groups = new LinkedHashMap<>();
        for (LandMapPayload.Area area : ClientLandMap.areas()) {
            if (area.kind() == 0 || area.kind() == 1) {
                groups.computeIfAbsent(area.kind() + ":" + area.group(), k -> new ArrayList<>()).add(area);
            }
        }
        List<Label> stateCityLabels = new ArrayList<>();
        g.enableScissor(x, y, x + w, y + h);
        g.pose().pushPose();
        g.pose().translate(x + w / 2f, y + h / 2f, 0);
        if (rotation != 0) {
            g.pose().mulPose(Axis.ZP.rotationDegrees(rotation));
        }
        g.pose().scale(zoom, zoom, 1);
        g.pose().translate(-(centerX - cx), -(centerZ - cz), 0);

        for (List<LandMapPayload.Area> group : groups.values()) {
            for (List<LandMapPayload.Area> component : components(group)) {
                drawComponent(g, component, cx, cz, thickness, withAlpha(group.get(0).color(), alpha));
                if (labels) {
                    stateCityLabels.add(labelFor(component, centerX, centerZ, x, y, w, h, zoom));
                }
            }
        }

        // Приваты: заливка и подпись владельца.
        List<Label> claimLabels = new ArrayList<>();
        for (LandMapPayload.Area area : ClientLandMap.areas()) {
            if (area.kind() != 2) {
                continue;
            }
            g.fill(area.minX() - cx, area.minZ() - cz, area.maxX() + 1 - cx, area.maxZ() + 1 - cz,
                    withAlpha(0x55FFAA00, alpha));
            rect(g, area.minX() - cx, area.minZ() - cz, area.maxX() + 1 - cx, area.maxZ() + 1 - cz,
                    withAlpha(0xFFFFAA00, alpha), thickness);
            if (labels) {
                claimLabels.add(labelForArea(area, centerX, centerZ, x, y, w, h, zoom));
            }
        }
        g.pose().popPose();
        g.disableScissor();

        if (labels) {
            g.enableScissor(x, y, x + w, y + h);
            for (Label label : stateCityLabels) {
                drawLabel(g, label, x, y, w, h, zoom, 0xFFAA00);
            }
            for (Label label : claimLabels) {
                drawLabel(g, label, x, y, w, h, zoom, 0xFFFFAA00);
            }
            g.disableScissor();
        }
    }

    private static List<List<LandMapPayload.Area>> components(List<LandMapPayload.Area> group) {
        Map<Long, LandMapPayload.Area> cells = new HashMap<>();
        for (LandMapPayload.Area area : group) {
            cells.put(key(area.minX(), area.minZ()), area);
        }
        Set<Long> seen = new HashSet<>();
        List<List<LandMapPayload.Area>> result = new ArrayList<>();
        for (LandMapPayload.Area start : group) {
            long startKey = key(start.minX(), start.minZ());
            if (!seen.add(startKey)) {
                continue;
            }
            List<LandMapPayload.Area> component = new ArrayList<>();
            ArrayDeque<LandMapPayload.Area> queue = new ArrayDeque<>();
            queue.add(start);
            while (!queue.isEmpty()) {
                LandMapPayload.Area current = queue.poll();
                component.add(current);
                int size = current.maxX() - current.minX() + 1;
                for (int[] step : new int[][]{{size, 0}, {-size, 0}, {0, size}, {0, -size}}) {
                    LandMapPayload.Area next = cells.get(key(current.minX() + step[0], current.minZ() + step[1]));
                    if (next != null && seen.add(key(next.minX(), next.minZ()))) {
                        queue.add(next);
                    }
                }
            }
            result.add(component);
        }
        return result;
    }

    private static void drawComponent(GuiGraphics g, List<LandMapPayload.Area> component, int cx, int cz,
                                      int thickness, int color) {
        Set<Long> cells = new HashSet<>();
        for (LandMapPayload.Area area : component) {
            cells.add(key(area.minX(), area.minZ()));
        }
        for (LandMapPayload.Area area : component) {
            int size = area.maxX() - area.minX() + 1;
            int x1 = area.minX() - cx, z1 = area.minZ() - cz;
            int x2 = x1 + size, z2 = z1 + size;
            if (!cells.contains(key(area.minX(), area.minZ() - size))) {
                g.fill(x1, z1, x2, z1 + thickness, color);
            }
            if (!cells.contains(key(area.minX(), area.minZ() + size))) {
                g.fill(x1, z2 - thickness, x2, z2, color);
            }
            if (!cells.contains(key(area.minX() - size, area.minZ()))) {
                g.fill(x1, z1, x1 + thickness, z2, color);
            }
            if (!cells.contains(key(area.minX() + size, area.minZ()))) {
                g.fill(x2 - thickness, z1, x2, z2, color);
            }
        }
    }

    private static Label labelFor(List<LandMapPayload.Area> component, double centerX, double centerZ,
                                  int sx, int sy, int w, int h, float zoom) {
        int minX = Integer.MAX_VALUE, maxX = Integer.MIN_VALUE;
        int minZ = Integer.MAX_VALUE, maxZ = Integer.MIN_VALUE;
        for (LandMapPayload.Area area : component) {
            minX = Math.min(minX, area.minX());
            maxX = Math.max(maxX, area.maxX() + 1);
            minZ = Math.min(minZ, area.minZ());
            maxZ = Math.max(maxZ, area.maxZ() + 1);
        }
        double lx = (minX + maxX) / 2.0;
        double lz = (minZ + maxZ) / 2.0;
        final double centerLx = lx;
        final double centerLz = lz;
        if (component.stream().noneMatch(area -> area.minX() <= centerLx && area.maxX() + 1 >= centerLx
                && area.minZ() <= centerLz && area.maxZ() + 1 >= centerLz)) {
            LandMapPayload.Area nearest = component.get(0);
            double best = Double.MAX_VALUE;
            for (LandMapPayload.Area area : component) {
                double ax = (area.minX() + area.maxX() + 1) / 2.0;
                double az = (area.minZ() + area.maxZ() + 1) / 2.0;
                double dist = (ax - centerLx) * (ax - centerLx) + (az - centerLz) * (az - centerLz);
                if (dist < best) {
                    best = dist;
                    nearest = area;
                }
            }
            lx = (nearest.minX() + nearest.maxX() + 1) / 2.0;
            lz = (nearest.minZ() + nearest.maxZ() + 1) / 2.0;
        }
        Label label = labelForArea(component.get(0), centerX, centerZ, sx, sy, w, h, zoom);
        // Дробные координаты, как у границ: иначе подписи прыгают по пикселям при сдвиге и масштабе карты.
        return new Label(label.text, (float) (sx + w / 2.0 + (lx - centerX) * zoom),
                (float) (sy + h / 2.0 + (lz - centerZ) * zoom),
                component.get(0).enclave(), component.get(0).kind());
    }

    private static Label labelForArea(LandMapPayload.Area area, double centerX, double centerZ,
                                      int sx, int sy, int w, int h, float zoom) {
        double lx = (area.minX() + area.maxX() + 1) / 2.0;
        double lz = (area.minZ() + area.maxZ() + 1) / 2.0;
        return new Label(area.label(), (float) (sx + w / 2.0 + (lx - centerX) * zoom),
                (float) (sy + h / 2.0 + (lz - centerZ) * zoom), area.enclave(), area.kind());
    }

    private static void drawLabel(GuiGraphics g, Label label, int x, int y, int w, int h, float zoom, int color) {
        if (label.x < x || label.x > x + w || label.y < y || label.y > y + h) {
            return;
        }
        float maxScale = label.kind == 0 ? 4.0f : 2.0f;
        float scale = Mth.clamp(zoom, 0.5f, maxScale);
        Font font = Minecraft.getInstance().font;
        g.pose().pushPose();
        g.pose().translate(label.x, label.y, 0);
        g.pose().scale(scale, scale, 1);
        g.drawString(font, label.text, -font.width(label.text) / 2, -4, color, true);
        if (label.enclave) {
            g.pose().pushPose();
            g.pose().translate(0, 9, 0);
            g.pose().scale(0.55f, 0.55f, 1);
            g.drawString(font, "Анклав", -font.width("Анклав") / 2, 0, 0xFFB0B0B0, false);
            g.pose().popPose();
        }
        g.pose().popPose();
    }

    private static void rect(GuiGraphics g, int x1, int z1, int x2, int z2, int color, int thickness) {
        g.fill(x1, z1, x2, z1 + thickness, color);
        g.fill(x1, z2 - thickness, x2, z2, color);
        g.fill(x1, z1, x1 + thickness, z2, color);
        g.fill(x2 - thickness, z1, x2, z2, color);
    }

    private static int withAlpha(int color, float alpha) {
        return Math.round((color >>> 24) * alpha) << 24 | color & 0xFFFFFF;
    }

    private static long key(int x, int z) {
        return ((long) x << 32) ^ (z & 0xFFFFFFFFL);
    }

    private record Label(String text, float x, float y, boolean enclave, int kind) {}

    private ClientLandOverlay() {}
}
