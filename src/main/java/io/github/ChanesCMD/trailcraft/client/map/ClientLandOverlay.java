package io.github.ChanesCMD.trailcraft.client.map;

import com.mojang.math.Axis;
import io.github.ChanesCMD.trailcraft.land.LandMapPayload;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.Font;

/** Рисует границы и подписи государств/городов/приватов поверх карты. */
public final class ClientLandOverlay {
    public static void draw(GuiGraphics g, int x, int y, int w, int h, double centerX, double centerZ,
                            float zoom, float rotation, float alpha, boolean labels) {
        if (ClientLandMap.areas().isEmpty()) {
            return;
        }
        g.pose().pushPose();
        g.pose().translate(x + w / 2f, y + h / 2f, 0);
        if (rotation != 0) {
            g.pose().mulPose(Axis.ZP.rotationDegrees(rotation));
        }
        g.enableScissor(x, y, x + w, y + h);
        for (LandMapPayload.Area area : ClientLandMap.areas()) {
            if (area.kind() == 2) {
                continue;
            }
            int x1 = sx(area.minX(), centerX, zoom);
            int x2 = sx(area.maxX() + 1, centerX, zoom);
            int y1 = sy(area.minZ(), centerZ, zoom);
            int y2 = sy(area.maxZ() + 1, centerZ, zoom);
            int color = area.color();
            rect(g, x1, y1, x2, y2, withAlpha(color, alpha), 1);
        }
        for (LandMapPayload.Area area : ClientLandMap.areas()) {
            if (area.kind() != 2) {
                continue;
            }
            int x1 = sx(area.minX(), centerX, zoom);
            int x2 = sx(area.maxX() + 1, centerX, zoom);
            int y1 = sy(area.minZ(), centerZ, zoom);
            int y2 = sy(area.maxZ() + 1, centerZ, zoom);
            g.fill(x1, y1, x2, y2, withAlpha(0x55FFAA00, alpha));
            rect(g, x1, y1, x2, y2, withAlpha(0xFFFFAA00, alpha), 1);
        }
        g.disableScissor();
        g.pose().popPose();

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

    private static int sx(double worldX, double centerX, float zoom) {
        return (int) Math.round((worldX - centerX) * zoom);
    }

    private static int sy(double worldZ, double centerZ, float zoom) {
        return (int) Math.round((worldZ - centerZ) * zoom);
    }

    private static void rect(GuiGraphics g, int x1, int y1, int x2, int y2, int color, int thickness) {
        g.fill(x1, y1, x2, y1 + thickness, color);
        g.fill(x1, y2 - thickness, x2, y2, color);
        g.fill(x1, y1, x1 + thickness, y2, color);
        g.fill(x2 - thickness, y1, x2, y2, color);
    }

    private static int withAlpha(int color, float alpha) {
        return Math.round((color >>> 24) * alpha) << 24 | color & 0xFFFFFF;
    }

    private ClientLandOverlay() {}
}
