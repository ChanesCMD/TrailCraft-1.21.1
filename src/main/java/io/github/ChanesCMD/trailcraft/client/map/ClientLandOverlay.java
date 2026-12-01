package io.github.ChanesCMD.trailcraft.client.map;

import com.mojang.math.Axis;
import io.github.ChanesCMD.trailcraft.land.LandMapPayload;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;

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
        g.enableScissor(x, y, x + w, y + h);
        g.pose().pushPose();
        g.pose().translate(x + w / 2f, y + h / 2f, 0);
        if (rotation != 0) {
            g.pose().mulPose(Axis.ZP.rotationDegrees(rotation));
        }
        g.pose().scale(zoom, zoom, 1);
        g.pose().translate(-(centerX - cx), -(centerZ - cz), 0);

        for (LandMapPayload.Area area : ClientLandMap.areas()) {
            if (area.kind() == 2) {
                continue;
            }
            rect(g, area.minX() - cx, area.minZ() - cz, area.maxX() + 1 - cx, area.maxZ() + 1 - cz,
                    withAlpha(area.color(), alpha), thickness);
        }
        for (LandMapPayload.Area area : ClientLandMap.areas()) {
            if (area.kind() != 2) {
                continue;
            }
            g.fill(area.minX() - cx, area.minZ() - cz, area.maxX() + 1 - cx, area.maxZ() + 1 - cz,
                    withAlpha(0x55FFAA00, alpha));
            rect(g, area.minX() - cx, area.minZ() - cz, area.maxX() + 1 - cx, area.maxZ() + 1 - cz,
                    withAlpha(0xFFFFAA00, alpha), thickness);
        }
        g.pose().popPose();
        g.disableScissor();

        if (!labels) {
            return;
        }
        Font font = Minecraft.getInstance().font;
        for (LandMapPayload.Area area : ClientLandMap.areas()) {
            int x1 = (int) Math.round(x + w / 2.0 + (area.minX() - centerX) * zoom);
            int x2 = (int) Math.round(x + w / 2.0 + (area.maxX() + 1 - centerX) * zoom);
            int y1 = (int) Math.round(y + h / 2.0 + (area.minZ() - centerZ) * zoom);
            int y2 = (int) Math.round(y + h / 2.0 + (area.maxZ() + 1 - centerZ) * zoom);
            if (x2 - x1 < 26 || y2 - y1 < 10) {
                continue;
            }
            int tx = (x1 + x2 - font.width(area.label())) / 2;
            int ty = (y1 + y2) / 2 - 4;
            if (tx < x || tx > x + w || ty < y || ty > y + h) {
                continue;
            }
            g.drawString(font, area.label(), tx, ty, 0xFFFFFFFF, true);
        }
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

    private ClientLandOverlay() {}
}
