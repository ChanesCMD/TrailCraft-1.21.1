package io.github.ChanesCMD.trailcraft.land;

import io.github.ChanesCMD.trailcraft.TrailCraft;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.ArrayList;
import java.util.List;

/** Рассылает клиентам границы и роли для карты, принимает клейм с карты. */
@EventBusSubscriber(modid = TrailCraft.MODID)
public final class LandMapSync {
    @SubscribeEvent
    public static void onRegisterPayloads(RegisterPayloadHandlersEvent event) {
        var registrar = event.registrar("1");
        registrar.playToClient(LandMapPayload.TYPE, LandMapPayload.STREAM_CODEC,
                (payload, context) -> context.enqueueWork(() ->
                        io.github.ChanesCMD.trailcraft.client.map.ClientLandMap.set(payload)));
        registrar.playToClient(LandRolePayload.TYPE, LandRolePayload.STREAM_CODEC,
                (payload, context) -> context.enqueueWork(() ->
                        io.github.ChanesCMD.trailcraft.client.map.ClientLandRoles.set(payload)));
        registrar.playToClient(LandNoticePayload.TYPE, LandNoticePayload.STREAM_CODEC,
                (payload, context) -> context.enqueueWork(() ->
                        io.github.ChanesCMD.trailcraft.client.map.ClientLandNotice.show(payload)));
        registrar.playToClient(WandStatePayload.TYPE, WandStatePayload.STREAM_CODEC,
                (payload, context) -> context.enqueueWork(() ->
                        io.github.ChanesCMD.trailcraft.client.map.ClientWandState.set(payload)));
        registrar.playToClient(OpenLandPayload.TYPE, OpenLandPayload.STREAM_CODEC,
                (payload, context) -> context.enqueueWork(() -> {
                    io.github.ChanesCMD.trailcraft.client.gui.ClientLandData.set(payload.json());
                    Claim claim = payload.claimId().isEmpty()
                            ? null
                            : io.github.ChanesCMD.trailcraft.client.gui.ClientLandData.data.claimById(
                                    java.util.UUID.fromString(payload.claimId()));
                    if (claim != null) {
                        net.minecraft.client.Minecraft.getInstance().setScreen(
                                new io.github.ChanesCMD.trailcraft.client.gui.ClaimSettingsScreen(claim));
                    } else {
                        net.minecraft.client.Minecraft.getInstance().setScreen(
                                new io.github.ChanesCMD.trailcraft.client.gui.LandScreen(payload.tab(), payload.claimId()));
                    }
                }));
        registrar.playToServer(LandActionPayload.TYPE, LandActionPayload.STREAM_CODEC,
                (payload, context) -> context.enqueueWork(() -> {
                    if (context.player() instanceof ServerPlayer player) {
                        LandMapActions.handle(player, payload);
                    }
                }));
    }

    @SubscribeEvent
    public static void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            sendTo(player);
        }
    }

    @SubscribeEvent
    public static void onTick(ServerTickEvent.Post event) {
        if (event.getServer().getTickCount() % 100 == 0) {
            broadcast(event.getServer());
            for (ServerPlayer player : event.getServer().getPlayerList().getPlayers()) {
                if (player.getMainHandItem().is(io.github.ChanesCMD.trailcraft.init.ModItems.CLAIM_WAND.get())
                        || player.getOffhandItem().is(io.github.ChanesCMD.trailcraft.init.ModItems.CLAIM_WAND.get())) {
                    io.github.ChanesCMD.trailcraft.item.ClaimWandItem.sendState(player);
                }
            }
        }
    }

    /** Обновить карту и роли одному игроку. */
    public static void sendTo(ServerPlayer player) {
        player.connection.send(build(player.server));
        player.connection.send(roles(LandData.get(player.server.overworld()), player));
    }

    /** Сразу обновить карту и роли всем игрокам (после клейма с карты). */
    public static void broadcast(MinecraftServer server) {
        LandData data = LandData.get(server.overworld());
        PacketDistributor.sendToAllPlayers(build(server));
        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            player.connection.send(roles(data, player));
        }
    }

    public static LandMapPayload build(MinecraftServer server) {
        LandData data = LandData.get(server.overworld());
        List<LandMapPayload.Area> areas = new ArrayList<>();
        for (State state : data.states) {
            var main = state.mainComponent();
            for (LandCell cell : state.cells) {
                areas.add(new LandMapPayload.Area(LandMapPayload.KIND_STATE,
                        cell.x * LandCell.SIZE, cell.z * LandCell.SIZE,
                        (cell.x + 1) * LandCell.SIZE - 1, (cell.z + 1) * LandCell.SIZE - 1,
                        state.name, 0xFFFFD700, state.id.toString(), !main.contains(cell)));
            }
        }
        for (City city : data.cities) {
            for (ChunkKey chunk : city.chunks) {
                areas.add(new LandMapPayload.Area(LandMapPayload.KIND_CITY,
                        chunk.x * 16, chunk.z * 16,
                        chunk.x * 16 + 15, chunk.z * 16 + 15, city.name, 0xFF00AAFF, city.id.toString(), false));
            }
        }
        for (Claim claim : data.claims) {
            ServerPlayer owner = server.getPlayerList().getPlayer(claim.owner);
            String label = owner != null ? owner.getGameProfile().getName()
                    : server.getProfileCache().get(claim.owner)
                    .map(profile -> profile.getName())
                    .orElse(claim.owner.toString().substring(0, 8));
            areas.add(new LandMapPayload.Area(LandMapPayload.KIND_CLAIM,
                    claim.minX, claim.minZ, claim.maxX, claim.maxZ,
                    label, 0xFFFFAA00, claim.id.toString(), false));
        }
        return new LandMapPayload(areas);
    }

    /** Роли конкретного игрока: государство он ведёт (государь/зам) и города, где он мэр/зам. */
    private static LandRolePayload roles(LandData data, ServerPlayer player) {
        State state = data.stateOf(player.getUUID());
        String stateId = state != null
                && (state.sovereign.equals(player.getUUID()) || state.deputies.contains(player.getUUID()))
                ? state.id.toString() : "";
        List<String> cityIds = new ArrayList<>();
        for (City city : data.cities) {
            if (city.mayor.equals(player.getUUID()) || city.deputies.contains(player.getUUID())) {
                cityIds.add(city.id.toString());
            }
        }
        return new LandRolePayload(stateId, cityIds);
    }

    private LandMapSync() {}
}
