package io.github.ChanesCMD.trailcraft.client.gui;

import io.github.ChanesCMD.trailcraft.block.entity.GraveBlockEntity;
import io.github.ChanesCMD.trailcraft.inventory.GraveMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

/** Окно могилы: живой таймер и причина смерти над слотами. */
public class GraveScreen extends AbstractContainerScreen<GraveMenu> {
    private static final ResourceLocation TEXTURE =
            ResourceLocation.withDefaultNamespace("textures/gui/container/generic_54.png");

    public GraveScreen(GraveMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        this.imageHeight = 222;
        this.inventoryLabelY = this.imageHeight - 96 + 2;
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        String[] lines = title.getString().split("\n");
        int top = this.topPos - 8 - (lines.length + 1) * 10;
        int y = top;
        for (String line : lines) {
            graphics.drawString(font, line, leftPos + 8, y, 0xFFFFFFFF, true);
            y += 10;
        }
        int seconds = menu.secondsLeft();
        Component timer = seconds > 0
                ? Component.translatable("container.trailcraft.grave.timer.left",
                GraveBlockEntity.formatDuration(seconds * 1000L))
                : Component.translatable("container.trailcraft.grave.public");
        graphics.drawString(font, timer, leftPos + 8, top + lines.length * 10, 0xFFD37A, true);
    }

    @Override
    protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
        graphics.drawString(font, playerInventoryTitle, 8, imageHeight - 96 + 2, 0x404040, false);
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        graphics.blit(TEXTURE, leftPos, topPos, 0, 0, imageWidth, imageHeight);
    }
}
