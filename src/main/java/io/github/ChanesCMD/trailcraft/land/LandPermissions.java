package io.github.ChanesCMD.trailcraft.land;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;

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

    public static boolean canClaim(ServerPlayer player, LandData data, int minX, int maxX, int minZ, int maxZ) {
        City city = data.cityAtChunk(minX >> 4, minZ >> 4);
        if (city != null) {
            City other = data.cityAtChunk(maxX >> 4, maxZ >> 4);
            if (other == null || !other.id.equals(city.id)) {
                return false;
            }
            return city.mayor.equals(player.getUUID()) || city.deputies.contains(player.getUUID());
        }
        State state = data.stateAtCell(LandCell.of(minX, minZ));
        if (state == null) {
            return true;
        }
        State other = data.stateAtCell(LandCell.of(maxX, maxZ));
        return other != null && other.id.equals(state.id) && state.members.contains(player.getUUID());
    }

    private LandPermissions() {}
}
