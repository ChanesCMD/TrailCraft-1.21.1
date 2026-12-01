package io.github.ChanesCMD.trailcraft.client.gui;

import io.github.ChanesCMD.trailcraft.client.map.ClientLandMap;
import io.github.ChanesCMD.trailcraft.land.LandMapPayload;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;

/** Окно управления землями; вкладки открывают соответствующие разделы. */
public class LandScreen extends Screen {
    private static final String[] TABS = {"state", "city", "claim", "room"};
    private int tab;

    public LandScreen() {
        super(Component.translatable("gui.trailcraft.land.title"));
    }

    @Override
    protected void init() {
        int y = 30;
        for (int i = 0; i < TABS.length; i++) {
            int index = i;
            addRenderableWidget(Button.builder(Component.translatable("gui.trailcraft.land.tab." + TABS[i]),
                    b -> {
                        tab = index;
                        rebuildWidgets();
                    }).bounds(10 + i * 85, y, 80, 18).build());
        }
        addRenderableWidget(Button.builder(Component.translatable("gui.trailcraft.land.close"),
                b -> onClose()).bounds(width / 2 - 40, height - 28, 80, 18).build());
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        renderBackground(g, mouseX, mouseY, partialTick);
        super.render(g, mouseX, mouseY, partialTick);
        g.drawCenteredString(font, title, width / 2, 12, 0xFFFFFF);
        int y = 66;
        for (String line : lines()) {
            g.drawString(font, line, 20, y, 0xDDDDDD, false);
            y += 12;
        }
    }

    private List<String> lines() {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null) {
            return List.of();
        }
        int x = minecraft.player.getBlockX();
        int z = minecraft.player.getBlockZ();
        List<String> result = new ArrayList<>();
        for (LandMapPayload.Area area : ClientLandMap.areas()) {
            if (x < area.minX() || x > area.maxX() || z < area.minZ() || z > area.maxZ()) {
                continue;
            }
            String kind = switch (area.kind()) {
                case 0 -> "state";
                case 1 -> "city";
                default -> "claim";
            };
            if (tab == area.kind() || (tab == 3 && area.kind() == 2)) {
                result.add(Component.translatable("gui.trailcraft.land.line", kind, area.label()).getString());
            }
        }
        if (result.isEmpty()) {
            result.add(Component.translatable("gui.trailcraft.land.empty").getString());
        }
        result.add(" ");
        result.add(Component.translatable("gui.trailcraft.land.hint").getString());
        return result;
    }

    private static void command(String command) {
        if (Minecraft.getInstance().player != null) {
            Minecraft.getInstance().player.connection.sendCommand(command);
        }
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
