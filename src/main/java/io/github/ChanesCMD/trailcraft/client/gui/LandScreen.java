package io.github.ChanesCMD.trailcraft.client.gui;

import io.github.ChanesCMD.trailcraft.land.City;
import io.github.ChanesCMD.trailcraft.land.Claim;
import io.github.ChanesCMD.trailcraft.land.LandData;
import io.github.ChanesCMD.trailcraft.land.LandFlags;
import io.github.ChanesCMD.trailcraft.land.Room;
import io.github.ChanesCMD.trailcraft.land.State;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/** Списки своих государств, городов, приватов и комнат. */
public class LandScreen extends Screen {
    private static final String[] TABS = {"state", "city", "claim", "room"};
    private int tab;
    private final List<Row> rows = new ArrayList<>();

    private record Row(String label, Claim claim, Room room) {}

    public LandScreen(String tab, String claimId) {
        super(Component.translatable("gui.trailcraft.land.title"));
        for (int i = 0; i < TABS.length; i++) {
            if (TABS[i].equals(tab)) {
                this.tab = i;
            }
        }
    }

    @Override
    protected void init() {
        rows.clear();
        LandData data = ClientLandData.data;
        UUID player = Minecraft.getInstance().player == null ? null : Minecraft.getInstance().player.getUUID();
        if (player != null) {
            switch (tab) {
                case 0 -> {
                    for (State state : data.states) {
                        if (state.members.contains(player)) {
                            rows.add(new Row(state.name + "  (" + state.cells.size() + " клеток)", null, null));
                        }
                    }
                }
                case 1 -> {
                    for (City city : data.cities) {
                        if (city.mayor.equals(player) || city.deputies.contains(player)
                                || city.builders.contains(player) || city.residents.contains(player)) {
                            rows.add(new Row(city.name + "  (" + city.chunks.size() + " чанков)", null, null));
                        }
                    }
                }
                case 2 -> {
                    for (Claim claim : data.claimsOf(player)) {
                        rows.add(new Row("Приват [" + claim.minX + ", " + claim.minZ + "]", claim, null));
                    }
                }
                default -> {
                    for (Claim claim : data.claimsOf(player)) {
                        for (Room room : data.roomsOf(claim.id)) {
                            rows.add(new Row((room.name.isEmpty() ? "Комната" : room.name)
                                    + "  [" + room.minX + ", " + room.minY + ", " + room.minZ + "]", null, room));
                        }
                    }
                }
            }
        }

        for (int i = 0; i < TABS.length; i++) {
            int index = i;
            addRenderableWidget(Button.builder(Component.translatable("gui.trailcraft.land.tab." + TABS[i]),
                    b -> {
                        tab = index;
                        rebuildWidgets();
                    }).bounds(10 + i * 85, 30, 80, 18).build());
        }
        if (tab == 0 || tab == 1) {
            addRenderableWidget(Button.builder(Component.translatable("gui.trailcraft.land.create"),
                    b -> Minecraft.getInstance().setScreen(new LandCreateScreen(tab == 1)))
                    .bounds(width - 100, 30, 90, 18).build());
        }
        addRenderableWidget(Button.builder(Component.translatable("gui.trailcraft.land.close"),
                b -> onClose()).bounds(width / 2 - 40, height - 28, 80, 18).build());
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        renderBackground(g, mouseX, mouseY, partialTick);
        super.render(g, mouseX, mouseY, partialTick);
        g.drawCenteredString(font, title, width / 2, 12, 0xFFFFFF);
        int y = 64;
        if (rows.isEmpty()) {
            g.drawCenteredString(font, Component.translatable("gui.trailcraft.land.empty"), width / 2, y, 0xAAAAAA);
        }
        for (Row row : rows) {
            boolean hover = mouseX >= 20 && mouseX <= width - 20 && mouseY >= y - 2 && mouseY <= y + 11;
            if (hover) {
                g.fill(18, y - 2, width - 18, y + 11, 0x33FFFFFF);
            }
            g.drawString(font, row.label(), 22, y, hover ? 0xFFFF88 : 0xE0E0E0, false);
            y += 14;
        }
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0) {
            int y = 64;
            for (Row row : rows) {
                if (mouseX >= 20 && mouseX <= width - 20 && mouseY >= y - 2 && mouseY <= y + 11) {
                    if (row.claim() != null) {
                        Minecraft.getInstance().setScreen(new ClaimSettingsScreen(row.claim()));
                    } else if (row.room() != null) {
                        Minecraft.getInstance().setScreen(new RoomSettingsScreen(row.room()));
                    }
                    return true;
                }
                y += 14;
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
