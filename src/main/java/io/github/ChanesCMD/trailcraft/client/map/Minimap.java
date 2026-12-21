package io.github.ChanesCMD.trailcraft.client.map;

import io.github.ChanesCMD.trailcraft.client.ClientConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

/**
 * Миникарта (ТЗ, раздел 4; размер — в настройках карты, по умолчанию 66×66): блоки вокруг игрока (масштаб 0,5, 1 или 2 пикселя на блок — в настройках), север сверху (или по взгляду игрока, если включён поворот), из памяти атласа (MapCache, MapTiles).
 * Карта плавно едет за игроком (позиция с учётом доли тика), игрок всегда в середине — маленькая белая стрелка
 * в 8 направлениях.
 */
public final class Minimap {
    /** Размер миникарты сейчас (настройка игрока, по умолчанию 66). */
    public static int size() {
        return ClientConfig.minimapSize();
    }

    /**
     * Рисует миникарту в (x, y). Непрозрачность и поворот по взгляду — из настроек. При повороте стрелка игрока
     * всегда смотрит вверх, а север показывает красная буква N на краю.
     */
    public static void render(GuiGraphics g, int x, int y, Player player, float partialTick) {
        int size = size(), map = size - 2;
        float alpha = ClientConfig.minimapOpacity();
        boolean rotate = ClientConfig.minimapRotate();
        float yaw = player.getViewYRot(partialTick);
        Vec3 pos = player.getPosition(partialTick);
        // Рамка: тёмная сверху-слева, светлая снизу-справа, чёрная подложка — всё с непрозрачностью карты
        g.fill(x, y, x + size, y + size, withAlpha(0xFF373737, alpha));
        g.fill(x + 1, y + 1, x + size, y + size, withAlpha(0xFFFFFFFF, alpha));
        g.fill(x + 1, y + 1, x + size - 1, y + size - 1, withAlpha(0xFF000000, alpha));
        float rotation = rotate ? 180 - yaw : 0;
        MapTiles.draw(g, player.level().dimension().location(), x + 1, y + 1, map, map, pos.x, pos.z, ClientConfig.minimapZoom().scale, rotation, alpha);
        MapGrid.draw(g, player.level().dimension().location(), x + 1, y + 1, map, map, pos.x, pos.z,
                ClientConfig.minimapZoom().scale, rotation, MapGrid.seed(), true);
        ClientLandOverlay.draw(g, x + 1, y + 1, map, map, pos.x, pos.z,
                ClientConfig.minimapZoom().scale, rotation, alpha, !rotate);
        int cx = x + 1 + map / 2, cy = y + 1 + map / 2;
        if (rotate) {
            playerMarker(g, cx, cy, 180);
            // Север идёт по периметру квадрата: направление растягивается до края, а не до окружности
            double angle = Math.toRadians(rotation), dx = Math.sin(angle), dy = -Math.cos(angle);
            double reach = (map / 2.0 - 5) / Math.max(Math.abs(dx), Math.abs(dy));
            Font font = Minecraft.getInstance().font;
            g.drawString(font, "N", (int) Math.round(cx + dx * reach) - font.width("N") / 2,
                    (int) Math.round(cy + dy * reach) - 4, 0xFFFF5555, true);
        } else {
            playerMarker(g, cx, cy, yaw);
        }
    }

    /** Цвет с прозрачностью, умноженной на alpha. */
    private static int withAlpha(int argb, float alpha) {
        return Math.round((argb >>> 24) * alpha) << 24 | argb & 0xFFFFFF;
    }

    /** Стрелка 3×3 на север и на северо-восток; остальные 6 направлений — повороты на 90°. */
    private static final String[] ARROW_N = {".#.", "###", "#.#"};
    private static final String[] ARROW_NE = {"###", ".##", "#.#"};

    /**
     * Стрелка игрока 3×3 в чёрной обводке (всего 5×5), смотрит в одно из 8 направлений по взгляду;
     * (cx, cy) — точка игрока на экране, yaw — поворот игрока в градусах.
     */
    public static void playerMarker(GuiGraphics g, float cx, float cy, float yaw) {
        // Дробная часть переносится позой, как у границ государства: стрелка едет плавно, а не по пикселям.
        int ix = (int) Math.floor(cx), iy = (int) Math.floor(cy);
        g.pose().pushPose();
        g.pose().translate(cx - ix, cy - iy, 0);
        int dir = Math.floorMod(Math.round((yaw + 180) / 45f), 8); // 0 — север, дальше по часовой
        boolean[][] arrow = new boolean[3][3];
        String[] base = dir % 2 == 0 ? ARROW_N : ARROW_NE;
        for (int r = 0; r < 3; r++) {
            for (int c = 0; c < 3; c++) {
                arrow[r][c] = base[r].charAt(c) == '#';
            }
        }
        for (int turn = 0; turn < dir / 2; turn++) {
            boolean[][] rotated = new boolean[3][3];
            for (int r = 0; r < 3; r++) {
                for (int c = 0; c < 3; c++) {
                    rotated[r][c] = arrow[2 - c][r];
                }
            }
            arrow = rotated;
        }
        for (int pass = 0; pass < 2; pass++) {
            for (int r = 0; r < 3; r++) {
                for (int c = 0; c < 3; c++) {
                    if (arrow[r][c]) {
                        int px = ix - 1 + c, py = iy - 1 + r;
                        if (pass == 0) {
                            g.fill(px - 1, py - 1, px + 2, py + 2, 0xFF000000);
                        } else {
                            g.fill(px, py, px + 1, py + 1, 0xFFFFFFFF);
                        }
                    }
                }
            }
        }
        g.pose().popPose();
    }

    private Minimap() {}
}
