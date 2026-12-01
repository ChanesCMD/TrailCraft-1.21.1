package io.github.ChanesCMD.trailcraft.client.gui;

import io.github.ChanesCMD.trailcraft.land.Claim;
import io.github.ChanesCMD.trailcraft.land.LandFlag;
import io.github.ChanesCMD.trailcraft.land.LandFlags;
import io.github.ChanesCMD.trailcraft.land.Room;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;

/** Настройки привата: флаги и комнаты внутри. */
public class ClaimSettingsScreen extends Screen {
    private final Claim claim;
    private final List<Room> rooms = new ArrayList<>();

    public ClaimSettingsScreen(Claim claim) {
        super(Component.literal("Приват"));
        this.claim = claim;
        this.rooms.addAll(ClientLandData.data.roomsOf(claim.id));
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
        g.drawCenteredString(font, "Приват [" + claim.minX + ", " + claim.minZ + "] — "
                + (claim.maxX - claim.minX + 1) + "×" + (claim.maxZ - claim.minZ + 1), width / 2, 12, 0xFFFFFF);

        int y = 38;
        g.drawString(font, "Флаги", 18, y - 12, 0xFFFFAA);
        for (LandFlag flag : LandFlag.values()) {
            boolean value = claim.flags.getOrDefault(flag.id(), LandFlags.claimDefault(flag));
            boolean hover = mouseX >= 16 && mouseX <= 210 && mouseY >= y - 2 && mouseY <= y + 10;
            g.drawString(font, (value ? "[+] " : "[-] ") + flag.id(), 18, y, value ? 0x66FF66 : 0xFF6666, false);
            y += 13;
        }

        g.drawString(font, "Комнаты", width / 2 + 20, 26, 0xFFFFAA);
        int ry = 40;
        if (rooms.isEmpty()) {
            g.drawString(font, "—", width / 2 + 22, ry, 0x999999, false);
        }
        for (Room room : rooms) {
            boolean hover = mouseX >= width / 2 + 18 && mouseX <= width - 20
                    && mouseY >= ry - 2 && mouseY <= ry + 10;
            g.drawString(font, (hover ? "> " : "  ") + (room.name.isEmpty() ? "Комната" : room.name),
                    width / 2 + 20, ry, hover ? 0xFFFF88 : 0xDDDDDD, false);
            ry += 13;
        }
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0) {
            int y = 38;
            for (LandFlag flag : LandFlag.values()) {
                if (mouseX >= 16 && mouseX <= 210 && mouseY >= y - 2 && mouseY <= y + 10) {
                    boolean value = claim.flags.getOrDefault(flag.id(), LandFlags.claimDefault(flag));
                    command("land setflag claim " + claim.id + " " + flag.id() + " " + !value);
                    claim.flags.put(flag.id(), !value);
                    return true;
                }
                y += 13;
            }
            int ry = 40;
            for (Room room : rooms) {
                if (mouseX >= width / 2 + 18 && mouseX <= width - 20
                        && mouseY >= ry - 2 && mouseY <= ry + 10) {
                    Minecraft.getInstance().setScreen(new RoomSettingsScreen(room));
                    return true;
                }
                ry += 13;
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    private static void command(String value) {
        if (Minecraft.getInstance().player != null) {
            Minecraft.getInstance().player.connection.sendCommand(value);
        }
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
