package io.github.ChanesCMD.trailcraft.client.gui;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** Создание государства или города по имени. */
public class LandCreateScreen extends Screen {
    private final boolean city;
    private EditBox name;

    public LandCreateScreen(boolean city) {
        super(Component.translatable(city ? "gui.trailcraft.land.create.city" : "gui.trailcraft.land.create.state"));
        this.city = city;
    }

    @Override
    protected void init() {
        name = new EditBox(font, width / 2 - 100, height / 2 - 30, 200, 18,
                Component.translatable("gui.trailcraft.land.name"));
        name.setMaxLength(24);
        addRenderableWidget(name);
        addRenderableWidget(Button.builder(Component.translatable("gui.trailcraft.land.create"),
                b -> create()).bounds(width / 2 - 60, height / 2 + 10, 120, 20).build());
        addRenderableWidget(Button.builder(Component.translatable("gui.trailcraft.land.close"),
                b -> onClose()).bounds(width / 2 - 40, height / 2 + 36, 80, 18).build());
    }

    private void create() {
        String value = name.getValue().trim();
        if (value.isEmpty() || Minecraft.getInstance().player == null) {
            return;
        }
        String safe = value.replaceAll("[^\\p{L}\\p{N}_-]", "");
        if (safe.isEmpty()) {
            return;
        }
        Minecraft.getInstance().player.connection.sendCommand("land " + (city ? "city" : "state") + " create " + safe);
        onClose();
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        renderBackground(g, mouseX, mouseY, partialTick);
        super.render(g, mouseX, mouseY, partialTick);
        g.drawCenteredString(font, title, width / 2, height / 2 - 58, 0xFFFFFF);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
