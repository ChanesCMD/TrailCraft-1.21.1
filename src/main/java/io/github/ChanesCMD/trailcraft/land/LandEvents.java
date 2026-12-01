package io.github.ChanesCMD.trailcraft.land;

import io.github.ChanesCMD.trailcraft.TrailCraft;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

import java.util.ArrayList;
import java.util.List;

@EventBusSubscriber(modid = TrailCraft.MODID)
public final class LandEvents {
    private static final long ORPHAN_MILLIS = 24L * 60L * 60L * 1000L;
    private static final long WARN_BEFORE = 60L * 60L * 1000L;

    @SubscribeEvent
    public static void onBreak(BlockEvent.BreakEvent event) {
        if (event.getPlayer() instanceof ServerPlayer player
                && !LandPermissions.canBuild(player, event.getPos())) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void onPlace(BlockEvent.EntityPlaceEvent event) {
        if (event.getEntity() instanceof ServerPlayer player
                && !LandPermissions.canBuild(player, event.getPos())) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void onInteract(PlayerInteractEvent.RightClickBlock event) {
        if (event.getEntity() instanceof ServerPlayer player
                && !LandPermissions.canUse(player, event.getPos())) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void onServerTick(ServerTickEvent.Post event) {
        MinecraftServer server = event.getServer();
        if (server.getTickCount() % 1200 != 0) {
            return;
        }
        LandData data = LandData.get(server.overworld());
        long now = System.currentTimeMillis();
        List<Claim> remove = new ArrayList<>();
        for (Claim claim : data.claims) {
            if (claim.orphanSince <= 0) {
                continue;
            }
            long gone = now - claim.orphanSince;
            ServerPlayer owner = server.getPlayerList().getPlayer(claim.owner);
            if (gone >= ORPHAN_MILLIS) {
                remove.add(claim);
                if (owner != null) {
                    owner.sendSystemMessage(Component.translatable("message.trailcraft.land.claim.removed"));
                }
            } else if (gone >= ORPHAN_MILLIS - WARN_BEFORE && owner != null) {
                owner.sendSystemMessage(Component.translatable("message.trailcraft.land.claim.expires"));
            }
        }
        if (!remove.isEmpty()) {
            for (Claim claim : remove) {
                data.rooms.removeIf(room -> room.claimId.equals(claim.id));
                data.claims.remove(claim);
            }
            data.setDirty();
        }
    }

    private LandEvents() {}
}
