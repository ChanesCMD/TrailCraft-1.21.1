package io.github.ChanesCMD.trailcraft.land;

import io.github.ChanesCMD.trailcraft.TrailCraft;
import io.github.ChanesCMD.trailcraft.init.ModItems;
import io.github.ChanesCMD.trailcraft.item.ClaimWandItem;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.util.TriState;
import net.neoforged.neoforge.event.entity.EntityMobGriefingEvent;
import net.neoforged.neoforge.event.entity.item.ItemTossEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.player.ItemEntityPickupEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.event.level.ExplosionEvent;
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
            return;
        }
        if (event.getPlacedBlock().is(Blocks.FIRE) && event.getLevel() instanceof ServerLevel level
                && level.dimension() == net.minecraft.world.level.Level.OVERWORLD
                && !LandFlags.allowed(LandData.get(level), event.getPos().getX(), event.getPos().getY(),
                event.getPos().getZ(), LandFlag.FIRE)) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void onExplosion(ExplosionEvent.Detonate event) {
        if (!(event.getLevel() instanceof ServerLevel level)
                || level.dimension() != net.minecraft.world.level.Level.OVERWORLD) {
            return;
        }
        LandData data = LandData.get(level);
        event.getAffectedBlocks().removeIf(pos -> !LandFlags.allowed(data, pos.getX(), pos.getY(), pos.getZ(),
                LandFlag.EXPLOSIONS));
    }

    @SubscribeEvent
    public static void onPvp(LivingIncomingDamageEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer victim)
                || !(event.getSource().getEntity() instanceof Player attacker)
                || attacker == victim
                || victim.level().dimension() != net.minecraft.world.level.Level.OVERWORLD) {
            return;
        }
        LandData data = LandData.get(victim.serverLevel());
        if (!LandFlags.allowed(data, victim.getBlockX(), victim.getBlockY(), victim.getBlockZ(), LandFlag.PVP)) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void onMobGriefing(EntityMobGriefingEvent event) {
        if (!(event.getEntity().level() instanceof ServerLevel level)
                || level.dimension() != net.minecraft.world.level.Level.OVERWORLD) {
            return;
        }
        LandData data = LandData.get(level);
        if (!LandFlags.allowed(data, event.getEntity().getBlockX(), event.getEntity().getBlockY(),
                event.getEntity().getBlockZ(), LandFlag.MOB_GRIEFING)) {
            event.setCanGrief(false);
        }
    }

    @SubscribeEvent
    public static void onItemToss(ItemTossEvent event) {
        Player player = event.getPlayer();
        if (!(player.level() instanceof ServerLevel level)
                || level.dimension() != net.minecraft.world.level.Level.OVERWORLD) {
            return;
        }
        LandData data = LandData.get(level);
        if (!LandPermissions.canLoot(player, player.blockPosition(), LandFlag.ITEM_DROP)) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void onItemPickup(ItemEntityPickupEvent.Pre event) {
        if (event.getPlayer().level().dimension() != net.minecraft.world.level.Level.OVERWORLD) {
            return;
        }
        if (!LandPermissions.canLoot(event.getPlayer(), event.getItemEntity().blockPosition(), LandFlag.ITEM_PICKUP)) {
            event.setCanPickup(TriState.FALSE);
        }
    }

    @SubscribeEvent
    public static void onInteract(PlayerInteractEvent.RightClickBlock event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }
        boolean wand = player.getMainHandItem().is(ModItems.CLAIM_WAND.get())
                || player.getOffhandItem().is(ModItems.CLAIM_WAND.get());
        if (wand) {
            if (player.isShiftKeyDown()) {
                Claim claim = LandData.get(player.serverLevel()).claimAt(player.getBlockX(), player.getBlockZ());
                OpenLandPayload.send(player, "claim", claim == null ? "" : claim.id.toString());
            } else {
                ClaimWandItem.setCorner(player, event.getPos(), false);
            }
            event.setCanceled(true);
            return;
        }
        if (!LandPermissions.canUse(player, event.getPos())) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void onLeftClick(PlayerInteractEvent.LeftClickBlock event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }
        if (player.getMainHandItem().is(ModItems.CLAIM_WAND.get())
                || player.getOffhandItem().is(ModItems.CLAIM_WAND.get())) {
            event.setCanceled(true);
            ClaimWandItem.setCorner(player, event.getPos(), true);
        }
    }

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player)
                || player.level().dimension() != net.minecraft.world.level.Level.OVERWORLD
                || player.tickCount % 5 != 0) {
            return;
        }
        if (!LandPermissions.canEnter(player, player.blockPosition())) {
            player.teleportTo(player.xo, player.yo, player.zo);
        }
    }

    @SubscribeEvent
    public static void onServerTick(ServerTickEvent.Post event) {
        MinecraftServer server = event.getServer();        if (server.getTickCount() % 1200 != 0) {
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
