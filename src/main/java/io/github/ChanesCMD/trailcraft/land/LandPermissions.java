package io.github.ChanesCMD.trailcraft.land;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;

/** Проверки прав для приватов, городов и государств. */
public final class LandPermissions {
    public static boolean canBuild(Player player, BlockPos pos) {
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
            if (room != null) {
                return claim.owner.equals(player.getUUID()) || room.allowed.contains(player.getUUID());
            }
            return claim.owner.equals(player.getUUID()) || claim.allowed.contains(player.getUUID());
        }
        City city = data.cityAtChunk(pos.getX() >> 4, pos.getZ() >> 4);
        if (city != null) {
            return city.mayor.equals(player.getUUID()) || city.deputies.contains(player.getUUID())
                    || city.builders.contains(player.getUUID());
        }
        State state = data.stateAtCell(LandCell.of(pos.getX(), pos.getZ()));
        return state == null || state.members.contains(player.getUUID());
    }

    public static boolean canUse(Player player, BlockPos pos) {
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
            if (room != null) {
                return claim.owner.equals(player.getUUID()) || room.allowed.contains(player.getUUID());
            }
            return claim.owner.equals(player.getUUID()) || claim.allowed.contains(player.getUUID());
        }
        return true;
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
