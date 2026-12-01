package io.github.ChanesCMD.trailcraft.client.gui;

import io.github.ChanesCMD.trailcraft.land.LandFlag;
import io.github.ChanesCMD.trailcraft.land.LandFlags;
import io.github.ChanesCMD.trailcraft.land.Room;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** Настройки комнаты: только флаги комнаты. */
public class RoomSettingsScreen extends Screen {
    private final Room room;

    public RoomSettingsScreen(Room room) {
        super(Component.literal("Комната"));
        this.room = room;
    }

    @Override
    protected void init() {
        addRenderableWidget(Button.builder(Component.translatable("gui.trailcraft.land.close"),
                b -> onClose()).bounds(width / 2 - 40, height - 28, 80, 18).build());
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        renderBackground(g, mouseX, mouseY, partialTick);
        super.render(g, mouseX, mouseY, partialTick);
        g.drawCenteredString(font, (room.name.isEmpty() ? "Комната" : room.name) + " [" + room.minX + ", "
                + room.minY + ", " + room.minZ + "]", width / 2, 12, 0xFFFFFF);
        int y = 42;
        for (LandFlag flag : LandFlag.values()) {
            boolean value = room.flags.getOrDefault(flag.id(), LandFlags.roomDefault(flag));
            boolean hover = mouseX >= 20 && mouseX <= width - 20 && mouseY >= y - 2 && mouseY <= y + 11;
            g.drawString(font, (value ? "[+] " : "[-] ") + flag.id(), 22, y,
                    value ? 0x66FF66 : 0xFF6666, hover);
            y += 15;
        }
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0) {
            int y = 42;
            for (LandFlag flag : LandFlag.values()) {
                if (mouseX >= 20 && mouseX <= width - 20 && mouseY >= y - 2 && mouseY <= y + 11) {
                    boolean value = room.flags.getOrDefault(flag.id(), LandFlags.roomDefault(flag));
                    if (Minecraft.getInstance().player != null) {
                        Minecraft.getInstance().player.connection.sendCommand(
                                "land setflag room " + room.id + " " + flag.id() + " " + !value);
                    }
                    room.flags.put(flag.id(), !value);
                    return true;
                }
                y += 15;
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
