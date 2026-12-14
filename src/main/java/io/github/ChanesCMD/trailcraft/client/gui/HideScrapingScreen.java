package io.github.ChanesCMD.trailcraft.client.gui;

import com.mojang.blaze3d.platform.NativeImage;
import io.github.ChanesCMD.trailcraft.TrailCraft;
import io.github.ChanesCMD.trailcraft.item.RawHideItem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.PacketDistributor;

import java.io.IOException;

/**
 * Мини-игра оскобления шкуры (item/RawHideItem): на шкуре пятна мездры в 1–2 слоя, их снимают ножом —
 * зажать ЛКМ и вести по клеткам. Задеть уже чистую клетку — порез; без порезов дают жир, с порезами — только шкуру.
 * Крестик под курсором показывает клетку, полоска снизу — сколько снято.
 */
public class HideScrapingScreen extends Screen {
    private static final int GRID = 16;
    private static final int CELL = 10;
    private static final int BOARD = GRID * CELL;
    private static final int PAD = 16;
    private static final int WIDTH = BOARD + PAD * 2;
    private static final int HEIGHT = BOARD + 96;

    /** Цвета пикселей шкуры, снятые с её текстуры (0, если текстура не нашлась). */
    private final int[][] hide = new int[GRID][GRID];
    /** Где вообще есть шкура (непрозрачные пиксели текстуры): мездру кладём только туда. */
    private final boolean[][] solid = new boolean[GRID][GRID];
    /** Мездра: 0 — чисто, 1–2 — слой. */
    private final int[][] flesh = new int[GRID][GRID];
    /** Порезы на клетках, которые уже были чистыми. */
    private final boolean[][] cut = new boolean[GRID][GRID];
    /** Клетки, обработанные за текущее нажатие: один слой (или один порез) за проход. */
    private final boolean[][] stroke = new boolean[GRID][GRID];
    private int total;
    private int removed;
    private int cuts;
    private boolean finished;
    private boolean sent;

    public HideScrapingScreen() {
        super(Component.translatable("gui.trailcraft.hide_scraping"));
        loadTexture();
        generate();
    }

    public static void open() {
        Minecraft.getInstance().setScreen(new HideScrapingScreen());
    }

    /** Текстура шкуры — та же, что у предмета в руке (raw_hide / small_raw_hide). */
    private void loadTexture() {
        var player = Minecraft.getInstance().player;
        if (player == null) {
            fillSolid();
            return;
        }
        ItemStack held = player.getMainHandItem();
        ResourceLocation id = BuiltInRegistries.ITEM.getKey(held.getItem());
        ResourceLocation texture = ResourceLocation.fromNamespaceAndPath(TrailCraft.MODID,
                "textures/item/" + id.getPath() + ".png");
        var resource = Minecraft.getInstance().getResourceManager().getResource(texture);
        if (resource.isEmpty()) {
            fillSolid();
            return;
        }
        boolean any = false;
        try (var in = resource.get().open(); NativeImage image = NativeImage.read(in)) {
            for (int y = 0; y < GRID; y++) {
                for (int x = 0; x < GRID; x++) {
                    hide[y][x] = image.getPixelRGBA(x, y);
                    if ((hide[y][x] >>> 24) != 0) {
                        solid[y][x] = true;
                        any = true;
                    }
                }
            }
        } catch (IOException ignored) {
            // без текстуры рисуем однотонные клетки
        }
        if (!any) {
            fillSolid();
        }
    }

    /** Если текстуры нет — считаем шкуру на всей доске, чтобы мини-игра не ломалась. */
    private void fillSolid() {
        for (int y = 0; y < GRID; y++) {
            for (int x = 0; x < GRID; x++) {
                solid[y][x] = true;
            }
        }
    }

    /** Пятна мездры: несколько кругов в 2 слоя с кольцом в 1 слой и редкие одиночные клетки — только на шкуре. */
    private void generate() {
        RandomSource random = RandomSource.create();
        for (int i = 0; i < 5; i++) {
            int cx = random.nextInt(GRID);
            int cy = random.nextInt(GRID);
            int r = 2 + random.nextInt(2);
            for (int y = Math.max(0, cy - r); y <= Math.min(GRID - 1, cy + r); y++) {
                for (int x = Math.max(0, cx - r); x <= Math.min(GRID - 1, cx + r); x++) {
                    if (!solid[y][x]) {
                        continue;
                    }
                    int d = (x - cx) * (x - cx) + (y - cy) * (y - cy);
                    if (d <= r * r) {
                        flesh[y][x] = Math.max(flesh[y][x], d <= (r - 1) * (r - 1) ? 2 : 1);
                    }
                }
            }
        }
        for (int i = 0; i < 10; i++) {
            int x = random.nextInt(GRID);
            int y = random.nextInt(GRID);
            if (solid[y][x] && flesh[y][x] == 0) {
                flesh[y][x] = 1;
            }
        }
        for (int y = 0; y < GRID; y++) {
            for (int x = 0; x < GRID; x++) {
                total += flesh[y][x];
            }
        }
        if (total == 0) {
            fillSolid();
            for (int y = 0; y < GRID; y++) {
                for (int x = 0; x < GRID; x++) {
                    flesh[y][x] = 1;
                    total++;
                }
            }
        }
    }

    private int left() {
        return (width - WIDTH) / 2;
    }

    private int top() {
        return (height - HEIGHT) / 2;
    }

    private int boardX() {
        return left() + PAD;
    }

    private int boardY() {
        return top() + 26;
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        super.render(g, mouseX, mouseY, partialTick);
        UiDraw.panel(g, left(), top(), WIDTH, HEIGHT);
        g.drawString(font, title, left() + 8, top() + 7, UiDraw.LABEL, false);

        int x0 = boardX();
        int y0 = boardY();
        g.fill(x0 - 2, y0 - 2, x0 + BOARD + 2, y0 + BOARD + 2, 0xFF232323);
        UiDraw.frame(g, x0 - 3, y0 - 3, BOARD + 6, BOARD + 6, 0xFF191919, 0xFF565656, 0xFF191919);

        for (int y = 0; y < GRID; y++) {
            for (int x = 0; x < GRID; x++) {
                int px = x0 + x * CELL;
                int py = y0 + y * CELL;
                int color = hide[y][x];
                g.fill(px, py, px + CELL, py + CELL, (color >>> 24) == 0 ? 0xFF151515 : color);
                if (flesh[y][x] == 2) {
                    g.fill(px, py, px + CELL, py + CELL, (x + y) % 2 == 0 ? 0xFF7E3238 : 0xFF8C3A40);
                } else if (flesh[y][x] == 1) {
                    g.fill(px, py, px + CELL, py + CELL, (x + y) % 2 == 0 ? 0xFFB76A5E : 0xFFC47A6C);
                }
                if (cut[y][x]) {
                    for (int i = 2; i < CELL - 2; i++) {
                        g.fill(px + i, py + i, px + i + 1, py + i + 1, 0xFF4A1E1E);
                    }
                }
            }
        }

        int mx = (int) Math.floor((mouseX - x0) / (double) CELL);
        int my = (int) Math.floor((mouseY - y0) / (double) CELL);
        if (!finished && mx >= 0 && my >= 0 && mx < GRID && my < GRID) {
            int px = x0 + mx * CELL;
            int py = y0 + my * CELL;
            g.fill(px, py, px + CELL, py + 1, 0xFFFFE08A);
            g.fill(px, py + CELL - 1, px + CELL, py + CELL, 0xFFFFE08A);
            g.fill(px, py, px + 1, py + CELL, 0xFFFFE08A);
            g.fill(px + CELL - 1, py, px + CELL, py + CELL, 0xFFFFE08A);
        }

        int barY = y0 + BOARD + 6;
        UiDraw.frame(g, x0, barY, BOARD, 10, 0xFF373737, 0xFFFFFFFF, 0xFF262626);
        int fill = total == 0 ? BOARD - 2 : (BOARD - 2) * removed / total;
        if (fill > 0) {
            g.fill(x0 + 1, barY + 1, x0 + 1 + fill, barY + 9, 0xFF6FBF5A);
        }
        int percent = total == 0 ? 100 : removed * 100 / total;
        g.drawString(font, Component.translatable("gui.trailcraft.hide_scraping.progress", percent),
                x0, barY + 12, UiDraw.LABEL, false);
        g.drawString(font, Component.translatable("gui.trailcraft.hide_scraping.cuts", cuts),
                x0, barY + 22, cuts == 0 ? UiDraw.LABEL : 0xFFB04040, false);

        Component hint;
        int color;
        if (finished) {
            hint = Component.translatable(cuts == 0 ? "gui.trailcraft.hide_scraping.perfect"
                    : "gui.trailcraft.hide_scraping.damaged");
            color = cuts == 0 ? 0xFF4F8F3F : 0xFF8F5A3F;
        } else {
            hint = Component.translatable("gui.trailcraft.hide_scraping.hint");
            color = 0xFF707070;
        }
        g.drawString(font, hint, x0, barY + 36, color, false);
        g.drawString(font, Component.translatable(finished ? "gui.trailcraft.hide_scraping.done"
                        : "gui.trailcraft.hide_scraping.controls"),
                x0, barY + 47, finished ? 0xFF4F8F3F : 0xFF707070, false);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (finished) {
            sendResult();
            return true;
        }
        if (button == 0) {
            clearStroke();
            scrape(mouseX, mouseY, true);
        }
        return true;
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY) {
        if (!finished && button == 0) {
            scrape(mouseX, mouseY, false);
        }
        return true;
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        clearStroke();
        return super.mouseReleased(mouseX, mouseY, button);
    }

    private void clearStroke() {
        for (int y = 0; y < GRID; y++) {
            for (int x = 0; x < GRID; x++) {
                stroke[y][x] = false;
            }
        }
    }

    private void scrape(double mouseX, double mouseY, boolean press) {
        int x = (int) Math.floor((mouseX - boardX()) / (double) CELL);
        int y = (int) Math.floor((mouseY - boardY()) / (double) CELL);
        if (x < 0 || y < 0 || x >= GRID || y >= GRID) {
            return;
        }
        boolean changed = false;
        boolean cutNow = false;
        // порез — только если начать скоблить по уже чистой клетке; вести ножом по чистому можно
        if (press && flesh[y][x] == 0 && !cut[y][x]) {
            cut[y][x] = true;
            cuts++;
            changed = true;
            cutNow = true;
        }
        int radius = hasShiftDown() ? 1 : 0;
        for (int dy = -radius; dy <= radius; dy++) {
            for (int dx = -radius; dx <= radius; dx++) {
                int nx = x + dx;
                int ny = y + dy;
                if (nx < 0 || ny < 0 || nx >= GRID || ny >= GRID || stroke[ny][nx]) {
                    continue;
                }
                if (flesh[ny][nx] > 0) {
                    flesh[ny][nx]--;
                    removed++;
                    stroke[ny][nx] = true;
                    changed = true;
                }
            }
        }
        if (!changed) {
            return;
        }
        play(cutNow ? SoundEvents.SHEEP_SHEAR : SoundEvents.MUD_BREAK, cutNow ? 1.6f : 1.1f);
        if (removed >= total) {
            finished = true;
            play(SoundEvents.ARMOR_EQUIP_LEATHER.value(), 1.2f);
        }
    }

    private void play(net.minecraft.sounds.SoundEvent sound, float pitch) {
        Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(sound, pitch, 0.6f));
    }

    private void sendResult() {
        if (!finished || sent) {
            return;
        }
        sent = true;
        PacketDistributor.sendToServer(new RawHideItem.ScrapePayload(cuts));
        super.onClose();
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (finished && (keyCode == 32 || keyCode == 256)) {
            sendResult();
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public void onClose() {
        if (finished && !sent) {
            sendResult();
            return;
        }
        super.onClose();
    }
}
