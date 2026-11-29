package io.github.ChanesCMD.trailcraft.client.map;

import io.github.ChanesCMD.trailcraft.TrailCraft;
import io.github.ChanesCMD.trailcraft.client.ClientGear;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;

/**
 * При входе в ад с атласом в рюкзаке автоматически ставит метку «Портал» у точки входа.
 * Повторно у того же портала метку не дублирует.
 */
@EventBusSubscriber(modid = TrailCraft.MODID, value = Dist.CLIENT)
public final class PortalWaypoints {
    private static final int PORTAL_COLOR = 0xAA66FF;
    private static final int SAME_PORTAL = 8;
    private static ResourceLocation lastDimension;

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null || minecraft.level == null) {
            lastDimension = null;
            return;
        }
        ResourceLocation dimension = minecraft.level.dimension().location();
        boolean enteredNether = dimension.equals(Level.NETHER.location())
                && !dimension.equals(lastDimension);
        if (enteredNether && ClientGear.hasAtlas()) {
            addPortalWaypoint(minecraft);
        }
        lastDimension = dimension;
    }

    private static void addPortalWaypoint(Minecraft minecraft) {
        int x = minecraft.player.getBlockX();
        int y = minecraft.player.getBlockY();
        int z = minecraft.player.getBlockZ();
        for (Waypoints.Waypoint waypoint : Waypoints.inDimension(Level.NETHER.location())) {
            if (Math.abs(waypoint.x() - x) <= SAME_PORTAL
                    && Math.abs(waypoint.y() - y) <= SAME_PORTAL
                    && Math.abs(waypoint.z() - z) <= SAME_PORTAL) {
                return;
            }
        }
        String name = Component.translatable("gui.trailcraft.waypoint.portal").getString();
        Waypoints.add(new Waypoints.Waypoint(name, Level.NETHER.location(), x, y, z, PORTAL_COLOR));
    }

    private PortalWaypoints() {}
}
