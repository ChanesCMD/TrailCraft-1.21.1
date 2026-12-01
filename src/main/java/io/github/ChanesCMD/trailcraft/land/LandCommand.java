package io.github.ChanesCMD.trailcraft.land;

import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import io.github.ChanesCMD.trailcraft.TrailCraft;
import io.github.ChanesCMD.trailcraft.item.ClaimWandItem;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

import java.util.List;
import java.util.Set;
import java.util.UUID;

/** /land вЂ” Р±Р°Р·РѕРІС‹Рµ РєРѕРјР°РЅРґС‹ РіРѕСЃСѓРґР°СЂСЃС‚РІ, РіРѕСЂРѕРґРѕРІ, РїСЂРёРІР°С‚РѕРІ Рё РєРѕРјРЅР°С‚. */
@EventBusSubscriber(modid = TrailCraft.MODID)
public final class LandCommand {
    @SubscribeEvent
    public static void onRegisterCommands(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("land")
                .then(Commands.literal("gui")
                        .executes(ctx -> openGui(ctx, ""))
                        .then(Commands.argument("tab", StringArgumentType.word())
                                .executes(ctx -> openGui(ctx, StringArgumentType.getString(ctx, "tab")))))
                .then(Commands.literal("state")
                        .then(Commands.literal("create").then(Commands.argument("name", StringArgumentType.word())
                                .executes(ctx -> stateCreate(ctx, StringArgumentType.getString(ctx, "name")))))
                        .then(Commands.literal("join").then(Commands.argument("name", StringArgumentType.word())
                                .executes(ctx -> stateJoin(ctx, StringArgumentType.getString(ctx, "name")))))
                        .then(Commands.literal("leave").executes(LandCommand::stateLeave))
                        .then(Commands.literal("claim").executes(LandCommand::stateClaim))
                        .then(Commands.literal("unclaim").executes(LandCommand::stateUnclaim))
                        .then(Commands.literal("enclave").executes(LandCommand::stateEnclave))
                        .then(Commands.literal("appoint")
                                .then(Commands.argument("player", EntityArgument.player())
                                        .then(Commands.argument("role", StringArgumentType.word())
                                                .executes(ctx -> stateAppoint(ctx,
                                                        EntityArgument.getPlayer(ctx, "player"),
                                                        StringArgumentType.getString(ctx, "role"))))))
                        .then(Commands.literal("model").then(Commands.argument("mode", StringArgumentType.word())
                                .executes(ctx -> stateModel(ctx, StringArgumentType.getString(ctx, "mode"))))))
                .then(Commands.literal("city")
                        .then(Commands.literal("create").then(Commands.argument("name", StringArgumentType.word())
                                .executes(ctx -> cityCreate(ctx, StringArgumentType.getString(ctx, "name")))))
                        .then(Commands.literal("claim").executes(LandCommand::cityClaim))
                        .then(Commands.literal("appoint")
                                .then(Commands.argument("player", EntityArgument.player())
                                        .then(Commands.argument("role", StringArgumentType.word())
                                                .executes(ctx -> cityAppoint(ctx,
                                                        EntityArgument.getPlayer(ctx, "player"),
                                                        StringArgumentType.getString(ctx, "role")))))))
                .then(Commands.literal("claim")
                        .then(Commands.literal("create").executes(LandCommand::claimCreate))
                        .then(Commands.literal("remove").executes(LandCommand::claimRemove))
                        .then(Commands.literal("add")
                                .then(Commands.argument("player", EntityArgument.player())
                                        .executes(ctx -> claimAdd(ctx, EntityArgument.getPlayer(ctx, "player"))))))
                .then(Commands.literal("room")
                        .then(Commands.literal("create")
                                .then(Commands.argument("name", StringArgumentType.word())
                                        .executes(ctx -> roomCreate(ctx, StringArgumentType.getString(ctx, "name")))))
                        .then(Commands.literal("add")
                                .then(Commands.argument("name", StringArgumentType.word())
                                        .then(Commands.argument("player", EntityArgument.player())
                                                .executes(ctx -> roomAdd(ctx,
                                                        StringArgumentType.getString(ctx, "name"),
                                                        EntityArgument.getPlayer(ctx, "player")))))))
                .then(Commands.literal("flag")
                        .executes(LandCommand::flagList)
                        .then(Commands.argument("flag", StringArgumentType.word())
                                .then(Commands.argument("value", StringArgumentType.word())
                                        .executes(ctx -> flagSet(ctx,
                                                StringArgumentType.getString(ctx, "flag"),
                                                Boolean.parseBoolean(StringArgumentType.getString(ctx, "value")))))))
                .then(Commands.literal("setflag")
                        .then(Commands.argument("type", StringArgumentType.word())
                                .then(Commands.argument("id", StringArgumentType.word())
                                        .then(Commands.argument("flag", StringArgumentType.word())
                                                .then(Commands.argument("value", StringArgumentType.word())
                                                        .executes(ctx -> setFlagTarget(ctx,
                                                                StringArgumentType.getString(ctx, "type"),
                                                                StringArgumentType.getString(ctx, "id"),
                                                                StringArgumentType.getString(ctx, "flag"),
                                                                Boolean.parseBoolean(StringArgumentType.getString(ctx, "value"))))))))));
    }

    private static ServerPlayer player(CommandSourceStack source) {
        try {
            ServerPlayer player = source.getPlayerOrException();
            if (player.level().dimension() != net.minecraft.world.level.Level.OVERWORLD) {
                source.sendFailure(Component.translatable("commands.trailcraft.land.overworld_only"));
                return null;
            }
            return player;
        } catch (Exception e) {
            source.sendFailure(Component.translatable("commands.trailcraft.land.player_only"));
            return null;
        }
    }

    private static int openGui(CommandContext<CommandSourceStack> ctx, String tab) {
        ServerPlayer player = player(ctx.getSource());
        if (player == null) return 0;
        OpenLandPayload.send(player, tab, "");
        return 1;
    }

    private static int stateCreate(CommandContext<CommandSourceStack> ctx, String name) {        ServerPlayer player = player(ctx.getSource());
        if (player == null) return 0;
        LandData data = LandData.get(player.serverLevel());
        if (data.stateOf(player.getUUID()) != null) {
            ctx.getSource().sendFailure(Component.translatable("commands.trailcraft.land.state.exists"));
            return 0;
        }
        if (data.stateByName(name) != null) {
            ctx.getSource().sendFailure(Component.translatable("commands.trailcraft.land.state.name_taken"));
            return 0;
        }
        State state = new State(UUID.randomUUID(), name, player.getUUID(), System.currentTimeMillis());
        LandCell cell = LandCell.of(player.getBlockX(), player.getBlockZ());
        int minX = cell.x * LandCell.SIZE, minZ = cell.z * LandCell.SIZE;
        if (!LandPermissions.canFoundTerritory(data, player, minX, minX + LandCell.SIZE - 1,
                minZ, minZ + LandCell.SIZE - 1)) {
            ctx.getSource().sendFailure(Component.translatable("commands.trailcraft.land.territory.claim_block"));
            return 0;
        }
        state.cells.add(cell);
        state.capital = cell;
        data.states.add(state);
        data.setDirty();
        ctx.getSource().sendSuccess(() -> Component.translatable("commands.trailcraft.land.state.created", name), false);
        return 1;
    }

    private static int stateJoin(CommandContext<CommandSourceStack> ctx, String name) {
        ServerPlayer player = player(ctx.getSource());
        if (player == null) return 0;
        LandData data = LandData.get(player.serverLevel());
        State state = data.stateByName(name);
        if (state == null) {
            ctx.getSource().sendFailure(Component.translatable("commands.trailcraft.land.state.not_found"));
            return 0;
        }
        if (data.stateOf(player.getUUID()) != null) {
            ctx.getSource().sendFailure(Component.translatable("commands.trailcraft.land.state.already"));
            return 0;
        }
        if ("closed".equals(state.membership)) {
            ctx.getSource().sendFailure(Component.translatable("commands.trailcraft.land.state.closed"));
            return 0;
        }
        if ("apply".equals(state.membership)) {
            ctx.getSource().sendFailure(Component.translatable("commands.trailcraft.land.state.apply"));
            return 0;
        }
        state.members.add(player.getUUID());
        for (Claim claim : data.claimsOf(player.getUUID())) claim.orphanSince = 0;
        data.setDirty();
        ctx.getSource().sendSuccess(() -> Component.translatable("commands.trailcraft.land.state.joined", name), false);
        return 1;
    }

    private static int stateLeave(CommandContext<CommandSourceStack> ctx) {
        ServerPlayer player = player(ctx.getSource());
        if (player == null) return 0;
        LandData data = LandData.get(player.serverLevel());
        State state = data.stateOf(player.getUUID());
        if (state == null) return 0;
        if (state.sovereign.equals(player.getUUID())) {
            ctx.getSource().sendFailure(Component.translatable("commands.trailcraft.land.state.sovereign_leave"));
            return 0;
        }
        state.members.remove(player.getUUID());
        long now = System.currentTimeMillis();
        for (Claim claim : data.claimsOf(player.getUUID())) claim.orphanSince = now;
        data.setDirty();
        ctx.getSource().sendSuccess(() -> Component.translatable("commands.trailcraft.land.state.left"), false);
        return 1;
    }

    private static int stateClaim(CommandContext<CommandSourceStack> ctx) {
        ServerPlayer player = player(ctx.getSource());
        if (player == null) return 0;
        LandData data = LandData.get(player.serverLevel());
        State state = data.stateOf(player.getUUID());
        if (state == null) return 0;
        LandCell cell = LandCell.of(player.getBlockX(), player.getBlockZ());
        if (data.stateAtCell(cell) != null) return 0;
        boolean adjacent = state.cells.stream().anyMatch(c -> c.nextTo(cell));
        if (!adjacent) {
            ctx.getSource().sendFailure(Component.translatable("commands.trailcraft.land.state.not_adjacent"));
            return 0;
        }
        state.cells.add(cell);
        if (!state.validShape()) {
            state.cells.remove(cell);
            ctx.getSource().sendFailure(Component.translatable("commands.trailcraft.land.state.enclave_rules"));
            return 0;
        }
        data.setDirty();
        ctx.getSource().sendSuccess(() -> Component.translatable("commands.trailcraft.land.state.claimed"), false);
        return 1;
    }

    private static int stateEnclave(CommandContext<CommandSourceStack> ctx) {
        ServerPlayer player = player(ctx.getSource());
        if (player == null) return 0;
        LandData data = LandData.get(player.serverLevel());
        State state = data.stateOf(player.getUUID());
        if (state == null || (!state.sovereign.equals(player.getUUID())
                && !state.deputies.contains(player.getUUID()))) return 0;
        LandCell cell = LandCell.of(player.getBlockX(), player.getBlockZ());
        if (data.stateAtCell(cell) != null) return 0;
        Set<LandCell> main = state.mainComponent();
        if (main.isEmpty()) return 0;
        for (LandCell existing : state.cells) {
            int dx = Math.abs(existing.x - cell.x), dz = Math.abs(existing.z - cell.z);
            if (Math.max(dx, dz) <= 1) {
                ctx.getSource().sendFailure(Component.translatable("commands.trailcraft.land.state.enclave_touch"));
                return 0;
            }
        }
        int distance = main.stream().mapToInt(c -> Math.max(Math.abs(c.x - cell.x), Math.abs(c.z - cell.z)))
                .min().orElse(99);
        if (distance > 4) {
            ctx.getSource().sendFailure(Component.translatable("commands.trailcraft.land.state.enclave_far"));
            return 0;
        }
        int enclaves = 0;
        for (Set<LandCell> component : state.components()) {
            if (!component.equals(main)) enclaves++;
        }
        if (enclaves >= 5) {
            ctx.getSource().sendFailure(Component.translatable("commands.trailcraft.land.state.enclave_limit"));
            return 0;
        }
        state.cells.add(cell);
        if (!state.validShape()) {
            state.cells.remove(cell);
            return 0;
        }
        data.setDirty();
        ctx.getSource().sendSuccess(() -> Component.translatable("commands.trailcraft.land.state.enclave_created"), false);
        return 1;
    }

    private static int stateAppoint(CommandContext<CommandSourceStack> ctx, ServerPlayer target, String role) {
        ServerPlayer player = player(ctx.getSource());
        if (player == null) return 0;
        LandData data = LandData.get(player.serverLevel());
        State state = data.stateOf(player.getUUID());
        if (state == null || !state.sovereign.equals(player.getUUID())) return 0;
        if ("deputy".equals(role)) {
            state.deputies.add(target.getUUID());
            state.members.add(target.getUUID());
        } else if ("member".equals(role)) {
            state.members.add(target.getUUID());
        } else {
            return 0;
        }
        data.setDirty();
        return 1;
    }

    private static int stateUnclaim(CommandContext<CommandSourceStack> ctx) {
        ServerPlayer player = player(ctx.getSource());
        if (player == null) return 0;
        LandData data = LandData.get(player.serverLevel());
        State state = data.stateOf(player.getUUID());
        if (state == null || (!state.sovereign.equals(player.getUUID())
                && !state.deputies.contains(player.getUUID()))) return 0;
        LandCell cell = LandCell.of(player.getBlockX(), player.getBlockZ());
        if (state.cells.size() <= 1 || cell.equals(state.capital)) return 0;
        state.cells.remove(cell);
        if (!state.validShape()) {
            state.cells.add(cell);
            return 0;
        }
        data.setDirty();
        return 1;
    }

    private static int stateModel(CommandContext<CommandSourceStack> ctx, String mode) {
        ServerPlayer player = player(ctx.getSource());
        if (player == null) return 0;
        LandData data = LandData.get(player.serverLevel());
        State state = data.stateOf(player.getUUID());
        if (state == null || !state.sovereign.equals(player.getUUID())) return 0;
        if (!List.of("closed", "open", "apply").contains(mode)) return 0;
        state.membership = mode;
        data.setDirty();
        ctx.getSource().sendSuccess(() -> Component.translatable("commands.trailcraft.land.state.model", mode), false);
        return 1;
    }

    private static int cityCreate(CommandContext<CommandSourceStack> ctx, String name) {
        ServerPlayer player = player(ctx.getSource());
        if (player == null) return 0;
        LandData data = LandData.get(player.serverLevel());
        State state = data.stateOf(player.getUUID());
        if (state == null) return 0;
        ChunkKey chunk = ChunkKey.of(player.getBlockX(), player.getBlockZ());
        if (data.cityAtChunk(chunk.x, chunk.z) != null) return 0;
        BlockPos center = player.blockPosition();
        State cellState = data.stateAtCell(LandCell.of(center.getX(), center.getZ()));
        if (cellState == null || !cellState.id.equals(state.id)) return 0;
        for (City existing : data.cities) {
            if (existing.stateId.equals(state.id) && existing.name.equalsIgnoreCase(name)) {
                ctx.getSource().sendFailure(Component.translatable("commands.trailcraft.land.city.name_taken"));
                return 0;
            }
        }
        City city = new City(UUID.randomUUID(), state.id, name, player.getUUID(), System.currentTimeMillis());
        city.chunks.add(chunk);
        if (!LandPermissions.canFoundTerritory(data, player, chunk.x * 16, chunk.x * 16 + 15,
                chunk.z * 16, chunk.z * 16 + 15)) {
            ctx.getSource().sendFailure(Component.translatable("commands.trailcraft.land.territory.claim_block"));
            return 0;
        }
        data.cities.add(city);
        data.setDirty();
        ctx.getSource().sendSuccess(() -> Component.translatable("commands.trailcraft.land.city.created", name), false);
        return 1;
    }

    private static int cityClaim(CommandContext<CommandSourceStack> ctx) {
        ServerPlayer player = player(ctx.getSource());
        if (player == null) return 0;
        LandData data = LandData.get(player.serverLevel());
        ChunkKey chunk = ChunkKey.of(player.getBlockX(), player.getBlockZ());
        City city = null;
        for (City candidate : data.cities) {
            boolean role = candidate.mayor.equals(player.getUUID()) || candidate.deputies.contains(player.getUUID());
            if (role && candidate.chunks.stream().anyMatch(key -> key.nextTo(chunk))) {
                city = candidate;
                break;
            }
        }
        if (city == null) return 0;
        if (city.chunks.size() >= 36 || data.cityAtChunk(chunk.x, chunk.z) != null) return 0;
        State state = data.stateById(city.stateId);
        BlockPos center = player.blockPosition();
        if (state == null || data.stateAtCell(LandCell.of(center.getX(), center.getZ())) != state) return 0;
        city.chunks.add(chunk);
        data.setDirty();
        return 1;
    }

    private static int cityAppoint(CommandContext<CommandSourceStack> ctx, ServerPlayer target, String role) {
        ServerPlayer player = player(ctx.getSource());
        if (player == null) return 0;
        LandData data = LandData.get(player.serverLevel());
        for (City city : data.cities) {
            if (!city.mayor.equals(player.getUUID())) continue;
            if ("deputy".equals(role)) city.deputies.add(target.getUUID());
            else if ("builder".equals(role)) city.builders.add(target.getUUID());
            else if ("resident".equals(role)) city.residents.add(target.getUUID());
            else continue;
            data.setDirty();
            return 1;
        }
        return 0;
    }

    private static int claimCreate(CommandContext<CommandSourceStack> ctx) {
        ServerPlayer player = player(ctx.getSource());
        if (player == null) return 0;
        ClaimWandItem.Selection selection = ClaimWandItem.selection(player);
        if (selection == null || selection.first == null || selection.second == null) {
            ctx.getSource().sendFailure(Component.translatable("commands.trailcraft.land.selection_required"));
            return 0;
        }
        int sx = selection.sizeX(), sz = selection.sizeZ();
        if (sx < 5 || sz < 5 || sx > 80 || sz > 80) {
            ctx.getSource().sendFailure(Component.translatable("commands.trailcraft.land.claim.size"));
            return 0;
        }
        LandData data = LandData.get(player.serverLevel());
        if (data.claimsOf(player.getUUID()).size() >= 4) {
            ctx.getSource().sendFailure(Component.translatable("commands.trailcraft.land.claim.limit"));
            return 0;
        }
        if (!LandPermissions.canClaim(player, data, selection.minX(), selection.maxX(), selection.minZ(), selection.maxZ())) {
            ctx.getSource().sendFailure(Component.translatable("commands.trailcraft.land.claim.forbidden"));
            return 0;
        }
        if (overlaps(data, selection.minX(), selection.maxX(), selection.minZ(), selection.maxZ(), null)) {
            ctx.getSource().sendFailure(Component.translatable("commands.trailcraft.land.claim.overlap"));
            return 0;
        }
        City city = data.cityAtChunk(selection.center().getX() >> 4, selection.center().getZ() >> 4);
        Claim claim = new Claim(UUID.randomUUID(), player.getUUID(), city == null ? null : city.id,
                selection.minX(), selection.maxX(), selection.minZ(), selection.maxZ(), System.currentTimeMillis());
        data.claims.add(claim);
        data.setDirty();
        ClaimWandItem.clear(player);
        ctx.getSource().sendSuccess(() -> Component.translatable("commands.trailcraft.land.claim.created"), false);
        return 1;
    }

    private static int claimRemove(CommandContext<CommandSourceStack> ctx) {
        ServerPlayer player = player(ctx.getSource());
        if (player == null) return 0;
        LandData data = LandData.get(player.serverLevel());
        Claim claim = data.claimAt(player.getBlockX(), player.getBlockZ());
        if (claim == null || !claim.owner.equals(player.getUUID())) return 0;
        data.rooms.removeIf(room -> room.claimId.equals(claim.id));
        data.claims.remove(claim);
        data.setDirty();
        return 1;
    }

    private static int claimAdd(CommandContext<CommandSourceStack> ctx, ServerPlayer target) {
        ServerPlayer player = player(ctx.getSource());
        if (player == null) return 0;
        LandData data = LandData.get(player.serverLevel());
        Claim claim = data.claimAt(player.getBlockX(), player.getBlockZ());
        if (claim == null || !claim.owner.equals(player.getUUID())) return 0;
        claim.allowed.add(target.getUUID());
        data.setDirty();
        return 1;
    }

    private static int roomCreate(CommandContext<CommandSourceStack> ctx, String name) {
        ServerPlayer player = player(ctx.getSource());
        if (player == null) return 0;
        ClaimWandItem.Selection selection = ClaimWandItem.selection(player);
        if (selection == null || selection.first == null || selection.second == null) return 0;
        int sx = selection.sizeX(), sy = selection.sizeY(), sz = selection.sizeZ();
        if (sx < 3 || sy < 3 || sz < 3 || sx > 25 || sy > 25 || sz > 25) return 0;
        LandData data = LandData.get(player.serverLevel());
        Claim claim = data.claimAt(selection.center().getX(), selection.center().getZ());
        if (claim == null || !claim.owner.equals(player.getUUID())) return 0;
        if (selection.minX() <= claim.minX || selection.maxX() >= claim.maxX
                || selection.minZ() <= claim.minZ || selection.maxZ() >= claim.maxZ) return 0;
        if (data.roomsOf(claim.id).size() >= 8) return 0;
        for (Room existing : data.roomsOf(claim.id)) {
            if (selection.maxX() >= existing.minX && selection.minX() <= existing.maxX
                    && selection.maxY() >= existing.minY && selection.minY() <= existing.maxY
                    && selection.maxZ() >= existing.minZ && selection.minZ() <= existing.maxZ) return 0;
        }
        data.rooms.add(new Room(UUID.randomUUID(), claim.id, name,
                selection.minX(), selection.maxX(), selection.minY(), selection.maxY(),
                selection.minZ(), selection.maxZ(), System.currentTimeMillis()));
        data.setDirty();
        ClaimWandItem.clear(player);
        return 1;
    }

    private static int roomAdd(CommandContext<CommandSourceStack> ctx, String name, ServerPlayer target) {
        ServerPlayer player = player(ctx.getSource());
        if (player == null) return 0;
        LandData data = LandData.get(player.serverLevel());
        for (Claim claim : data.claimsOf(player.getUUID())) {
            for (Room room : data.roomsOf(claim.id)) {
                if (room.name.equalsIgnoreCase(name)) {
                    room.allowed.add(target.getUUID());
                    data.setDirty();
                    return 1;
                }
            }
        }
        return 0;
    }

    private static boolean overlaps(LandData data, int minX, int maxX, int minZ, int maxZ, UUID ignore) {
        for (Claim claim : data.claims) {
            if (ignore != null && claim.id.equals(ignore)) continue;
            if (maxX >= claim.minX && minX <= claim.maxX && maxZ >= claim.minZ && minZ <= claim.maxZ) return true;
        }
        return false;
    }

    private static int setFlagTarget(CommandContext<CommandSourceStack> ctx, String type, String rawId,
                                     String rawFlag, boolean value) {
        ServerPlayer player = player(ctx.getSource());
        if (player == null) return 0;
        LandFlag flag = LandFlag.byId(rawFlag);
        if (flag == null) return 0;
        UUID id;
        try {
            id = UUID.fromString(rawId);
        } catch (IllegalArgumentException e) {
            return 0;
        }
        LandData data = LandData.get(player.serverLevel());
        boolean ok = false;
        if ("claim".equals(type)) {
            Claim claim = data.claimById(id);
            if (claim != null && claim.owner.equals(player.getUUID())) {
                claim.flags.put(flag.id(), value);
                ok = true;
            }
        } else if ("room".equals(type)) {
            Room room = data.roomById(id);
            Claim claim = room == null ? null : data.claimById(room.claimId);
            if (room != null && claim != null && claim.owner.equals(player.getUUID())) {
                room.flags.put(flag.id(), value);
                ok = true;
            }
        } else if ("city".equals(type)) {
            City city = data.cityOf(id);
            if (city != null && city.mayor.equals(player.getUUID())) {
                city.flags.put(flag.id(), value);
                ok = true;
            }
        } else if ("state".equals(type)) {
            State state = data.stateById(id);
            if (state != null && state.sovereign.equals(player.getUUID())) {
                state.flags.put(flag.id(), value);
                ok = true;
            }
        }
        if (ok) {
            data.setDirty();
        }
        return ok ? 1 : 0;
    }

    private static int flagList(CommandContext<CommandSourceStack> ctx) {        ServerPlayer player = player(ctx.getSource());
        if (player == null) return 0;
        LandData data = LandData.get(player.serverLevel());
        StringBuilder line = new StringBuilder();
        for (LandFlag flag : LandFlag.values()) {
            line.append(flag.id()).append('=').append(LandFlags.allowed(data, player.getBlockX(), player.getBlockY(),
                    player.getBlockZ(), flag) ? "true" : "false").append(' ');
        }
        Component text = Component.literal(line.toString().trim());
        ctx.getSource().sendSuccess(() -> text, false);
        return 1;
    }

    private static int flagSet(CommandContext<CommandSourceStack> ctx, String name, boolean value) {
        ServerPlayer player = player(ctx.getSource());
        if (player == null) return 0;
        LandFlag flag = LandFlag.byId(name);
        if (flag == null) return 0;
        LandData data = LandData.get(player.serverLevel());
        int x = player.getBlockX(), y = player.getBlockY(), z = player.getBlockZ();
        Claim claim = data.claimAt(x, z);
        Room room = data.roomAt(x, y, z);
        if (room != null && claim != null && claim.owner.equals(player.getUUID())) {
            room.flags.put(flag.id(), value);
        } else if (claim != null && claim.owner.equals(player.getUUID())) {
            claim.flags.put(flag.id(), value);
        } else {
            City city = data.cityAtChunk(x >> 4, z >> 4);
            if (city != null && city.mayor.equals(player.getUUID())) {
                city.flags.put(flag.id(), value);
            } else {
                State state = data.stateAtCell(LandCell.of(x, z));
                if (state == null || !state.sovereign.equals(player.getUUID())) return 0;
                state.flags.put(flag.id(), value);
            }
        }
        data.setDirty();
        ctx.getSource().sendSuccess(() -> Component.translatable("commands.trailcraft.land.flag", flag.id(), value), false);
        return 1;
    }

    private LandCommand() {}
}

