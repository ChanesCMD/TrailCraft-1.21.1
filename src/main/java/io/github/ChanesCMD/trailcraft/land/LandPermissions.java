package io.github.ChanesCMD.trailcraft.land;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;

import java.util.UUID;

/** Проверки прав для приватов, городов и государств. */
public final class LandPermissions {
    public static boolean canBuild(Player player, BlockPos pos) {        if (!(player.level() instanceof ServerLevel level) || level.dimension() != net.minecraft.world.level.Level.OVERWORLD) {
            return true;
        }
        if (player.isCreative() && player.hasPermissions(2)) {
            return true;
        }
        LandData data = LandData.get((ServerLevel) player.level());
        Claim claim = data.claimAt(pos.getX(), pos.getZ());
        if (claim != null) {
            Room room = data.roomAt(pos.getX(), pos.getY(), pos.getZ());
            if (room != null) {
                if (claim.owner.equals(player.getUUID()) || room.allowed.contains(player.getUUID())) {
                    return true;
                }
                return LandFlags.allowed(data, pos.getX(), pos.getY(), pos.getZ(), LandFlag.BUILD);
            }
            if (claim.owner.equals(player.getUUID()) || claim.allowed.contains(player.getUUID())) {
                return true;
            }
            return LandFlags.allowed(data, pos.getX(), pos.getY(), pos.getZ(), LandFlag.BUILD);
        }
        City city = data.cityAtChunk(pos.getX() >> 4, pos.getZ() >> 4);
        if (city != null) {
            if (city.mayor.equals(player.getUUID()) || city.deputies.contains(player.getUUID())
                    || city.builders.contains(player.getUUID())) {
                return true;
            }
            return LandFlags.allowed(data, pos.getX(), pos.getY(), pos.getZ(), LandFlag.BUILD);
        }
        State state = data.stateAtCell(LandCell.of(pos.getX(), pos.getZ()));
        if (state == null) {
            return true;
        }
        return state.members.contains(player.getUUID())
                || LandFlags.allowed(data, pos.getX(), pos.getY(), pos.getZ(), LandFlag.BUILD);
    }

    public static boolean canUse(Player player, BlockPos pos) {
        return canUse(player, pos, player.level().getBlockState(pos));
    }

    public static boolean canUse(Player player, BlockPos pos, net.minecraft.world.level.block.state.BlockState state) {
        if (!(player.level() instanceof ServerLevel level) || level.dimension() != net.minecraft.world.level.Level.OVERWORLD) {
            return true;
        }
        if (player.isCreative() && player.hasPermissions(2)) {
            return true;
        }
        LandData data = LandData.get((ServerLevel) player.level());
        Claim claim = data.claimAt(pos.getX(), pos.getZ());
        LandFlag flag = state.getBlock() instanceof net.minecraft.world.level.block.DoorBlock
                || state.getBlock() instanceof net.minecraft.world.level.block.TrapDoorBlock
                || state.getBlock() instanceof net.minecraft.world.level.block.FenceGateBlock
                ? LandFlag.DOORS
                : state.hasBlockEntity() ? LandFlag.CONTAINERS : LandFlag.USE;
        if (claim != null) {
            Room room = data.roomAt(pos.getX(), pos.getY(), pos.getZ());
            if (room != null) {
                if (claim.owner.equals(player.getUUID()) || room.allowed.contains(player.getUUID())) {
                    return true;
                }
                return LandFlags.allowed(data, pos.getX(), pos.getY(), pos.getZ(), flag);
            }
            if (claim.owner.equals(player.getUUID()) || claim.allowed.contains(player.getUUID())) {
                return true;
            }
            return LandFlags.allowed(data, pos.getX(), pos.getY(), pos.getZ(), flag);
        }
        City city = data.cityAtChunk(pos.getX() >> 4, pos.getZ() >> 4);
        if (city != null) {
            if (city.mayor.equals(player.getUUID()) || city.deputies.contains(player.getUUID())
                    || city.builders.contains(player.getUUID()) || city.residents.contains(player.getUUID())) {
                return true;
            }
            return LandFlags.allowed(data, pos.getX(), pos.getY(), pos.getZ(), flag);
        }
        State landState = data.stateAtCell(LandCell.of(pos.getX(), pos.getZ()));
        if (landState != null && landState.members.contains(player.getUUID())) {
            return true;
        }
        return LandFlags.allowed(data, pos.getX(), pos.getY(), pos.getZ(), flag);
    }

    public static boolean canEnter(Player player, BlockPos pos) {
        if (!(player.level() instanceof ServerLevel level) || level.dimension() != net.minecraft.world.level.Level.OVERWORLD) {
            return true;
        }
        if (player.isCreative() && player.hasPermissions(2)) {
            return true;
        }
        LandData data = LandData.get((ServerLevel) player.level());
        Claim claim = data.claimAt(pos.getX(), pos.getZ());
        if (claim != null) {
            Room room = data.roomAt(pos.getX(), pos.getY(), pos.getZ());
            if (room != null && (claim.owner.equals(player.getUUID()) || room.allowed.contains(player.getUUID()))) {
                return true;
            }
            if (claim.owner.equals(player.getUUID()) || claim.allowed.contains(player.getUUID())) {
                return true;
            }
            return LandFlags.allowed(data, pos.getX(), pos.getY(), pos.getZ(), LandFlag.ENTRY);
        }
        City city = data.cityAtChunk(pos.getX() >> 4, pos.getZ() >> 4);
        if (city != null) {
            if (city.mayor.equals(player.getUUID()) || city.deputies.contains(player.getUUID())
                    || city.builders.contains(player.getUUID()) || city.residents.contains(player.getUUID())) {
                return true;
            }
            return LandFlags.allowed(data, pos.getX(), pos.getY(), pos.getZ(), LandFlag.ENTRY);
        }
        State state = data.stateAtCell(LandCell.of(pos.getX(), pos.getZ()));
        if (state != null && state.members.contains(player.getUUID())) {
            return true;
        }
        return LandFlags.allowed(data, pos.getX(), pos.getY(), pos.getZ(), LandFlag.ENTRY);
    }

    public static boolean canLoot(Player player, BlockPos pos, LandFlag flag) {        if (!(player.level() instanceof ServerLevel level) || level.dimension() != net.minecraft.world.level.Level.OVERWORLD) {
            return true;
        }
        if (player.isCreative() && player.hasPermissions(2)) {
            return true;
        }
        LandData data = LandData.get((ServerLevel) player.level());
        Claim claim = data.claimAt(pos.getX(), pos.getZ());
        if (claim != null) {
            Room room = data.roomAt(pos.getX(), pos.getY(), pos.getZ());
            if (room != null && (claim.owner.equals(player.getUUID()) || room.allowed.contains(player.getUUID()))) {
                return true;
            }
            if (claim.owner.equals(player.getUUID()) || claim.allowed.contains(player.getUUID())) {
                return true;
            }
            return LandFlags.allowed(data, pos.getX(), pos.getY(), pos.getZ(), flag);
        }
        City city = data.cityAtChunk(pos.getX() >> 4, pos.getZ() >> 4);
        if (city != null && (city.mayor.equals(player.getUUID()) || city.deputies.contains(player.getUUID())
                || city.builders.contains(player.getUUID()) || city.residents.contains(player.getUUID()))) {
            return true;
        }
        State state = data.stateAtCell(LandCell.of(pos.getX(), pos.getZ()));
        if (state != null && state.members.contains(player.getUUID())) {
            return true;
        }
        return LandFlags.allowed(data, pos.getX(), pos.getY(), pos.getZ(), flag);
    }

    public static boolean canFoundTerritory(LandData data, Player player,
                                            int minX, int maxX, int minZ, int maxZ) {
        for (Claim claim : data.claims) {
            if (claim.maxX < minX || claim.minX > maxX || claim.maxZ < minZ || claim.minZ > maxZ) {
                continue;
            }
            if (!claim.owner.equals(player.getUUID())) {
                return false;
            }
            // Свой приват можно включить, только если он целиком внутри ячейки и не касается её границы.
            if (claim.minX <= minX || claim.maxX >= maxX || claim.minZ <= minZ || claim.maxZ >= maxZ) {
                return false;
            }
        }
        return true;
    }

    public static boolean canClaim(ServerPlayer player, LandData data, int minX, int maxX, int minZ, int maxZ) {
        java.util.Set<UUID> cityIds = new java.util.HashSet<>();
        int c0 = minX >> 4, c1 = maxX >> 4, d0 = minZ >> 4, d1 = maxZ >> 4;
        for (int cx = c0; cx <= c1; cx++) {
            for (int cz = d0; cz <= d1; cz++) {
                City city = data.cityAtChunk(cx, cz);
                if (city != null) {
                    cityIds.add(city.id);
                }
            }
        }
        if (!cityIds.isEmpty()) {
            if (cityIds.size() > 1) {
                return false;
            }
            UUID cityId = cityIds.iterator().next();
            City city = data.cityOf(cityId);
            if (city == null) {
                return false;
            }
            for (int cx = c0; cx <= c1; cx++) {
                for (int cz = d0; cz <= d1; cz++) {
                    City at = data.cityAtChunk(cx, cz);
                    if (at == null || !at.id.equals(cityId)) {
                        return false;
                    }
                }
            }
            return city.mayor.equals(player.getUUID()) || city.deputies.contains(player.getUUID());
        }

        java.util.Set<UUID> stateIds = new java.util.HashSet<>();
        int e0 = Math.floorDiv(minX, LandCell.SIZE), e1 = Math.floorDiv(maxX, LandCell.SIZE);
        int f0 = Math.floorDiv(minZ, LandCell.SIZE), f1 = Math.floorDiv(maxZ, LandCell.SIZE);
        for (int cx = e0; cx <= e1; cx++) {
            for (int cz = f0; cz <= f1; cz++) {
                State state = data.stateAtCell(new LandCell(cx, cz));
                if (state != null) {
                    stateIds.add(state.id);
                }
            }
        }
        if (stateIds.isEmpty()) {
            return true;
        }
        if (stateIds.size() > 1) {
            return false;
        }
        UUID stateId = stateIds.iterator().next();
        State state = data.stateById(stateId);
        if (state == null) {
            return false;
        }
        for (int cx = e0; cx <= e1; cx++) {
            for (int cz = f0; cz <= f1; cz++) {
                State at = data.stateAtCell(new LandCell(cx, cz));
                if (at == null || !at.id.equals(stateId)) {
                    return false;
                }
            }
        }
        return state.members.contains(player.getUUID());
    }

    private LandPermissions() {}
}
