package io.github.ChanesCMD.trailcraft.item;

import io.github.ChanesCMD.trailcraft.land.Claim;
import io.github.ChanesCMD.trailcraft.land.LandData;
import io.github.ChanesCMD.trailcraft.land.LandPermissions;
import io.github.ChanesCMD.trailcraft.land.OpenLandPayload;
import io.github.ChanesCMD.trailcraft.land.Room;
import io.github.ChanesCMD.trailcraft.land.WandStatePayload;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/** Жезл: ЛКМ — первый угол, ПКМ — второй, Shift+ПКМ — меню приватов и комнат. */
public class ClaimWandItem extends Item {
    private static final Map<UUID, Selection> SELECTIONS = new HashMap<>();

    public ClaimWandItem(Properties properties) {
        super(properties);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.trailcraft.claim_wand.first").withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable("tooltip.trailcraft.claim_wand.second").withStyle(ChatFormatting.GRAY));
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Player player = context.getPlayer();
        if (player == null || context.getLevel().isClientSide) {
            return InteractionResult.SUCCESS;
        }
        if (!(player instanceof ServerPlayer serverPlayer)) {
            return InteractionResult.PASS;
        }
        if (player.isShiftKeyDown()) {
            Claim claim = LandData.get(serverPlayer.serverLevel()).claimAt(serverPlayer.getBlockX(), serverPlayer.getBlockZ());
            OpenLandPayload.send(serverPlayer, "claim", claim == null ? "" : claim.id.toString());
            return InteractionResult.CONSUME;
        }
        setCorner(serverPlayer, context.getClickedPos(), false);
        return InteractionResult.CONSUME;
    }

    /** Устанавливает угол и отправляет клиенту состояние для подсветки. */
    public static void setCorner(ServerPlayer player, BlockPos pos, boolean first) {
        Selection selection = SELECTIONS.computeIfAbsent(player.getUUID(), id -> new Selection());
        if (first) {
            selection.first = pos;
            player.displayClientMessage(Component.translatable("message.trailcraft.land.first",
                    pos.getX(), pos.getY(), pos.getZ()).withStyle(ChatFormatting.YELLOW), false);
        } else {
            selection.second = pos;
            player.displayClientMessage(Component.translatable("message.trailcraft.land.second",
                    pos.getX(), pos.getY(), pos.getZ()).withStyle(ChatFormatting.YELLOW), false);
        }
        if (selection.first != null && selection.second != null) {
            player.displayClientMessage(Component.translatable("message.trailcraft.land.selected",
                    selection.sizeX(), selection.sizeY(), selection.sizeZ()).withStyle(ChatFormatting.GREEN), false);
        }
        sendState(player);
    }

    public static void sendState(ServerPlayer player) {
        LandData data = LandData.get(player.serverLevel());
        Selection selection = SELECTIONS.get(player.getUUID());
        List<WandStatePayload.RoomBox> rooms = data.rooms.stream()
                .map(room -> new WandStatePayload.RoomBox(room.minX, room.minY, room.minZ,
                        room.maxX, room.maxY, room.maxZ))
                .toList();
        if (selection == null || selection.first == null || selection.second == null) {
            player.connection.send(new WandStatePayload(
                    selection != null && selection.first != null,
                    selection != null && selection.first != null ? selection.first.getX() : 0,
                    selection != null && selection.first != null ? selection.first.getY() : 0,
                    selection != null && selection.first != null ? selection.first.getZ() : 0,
                    selection != null && selection.second != null,
                    selection != null && selection.second != null ? selection.second.getX() : 0,
                    selection != null && selection.second != null ? selection.second.getY() : 0,
                    selection != null && selection.second != null ? selection.second.getZ() : 0,
                    false, false, rooms));
            return;
        }
        boolean claimValid = validClaim(player, data, selection);
        boolean roomValid = validRoom(player, data, selection);
        player.connection.send(new WandStatePayload(true, selection.first.getX(), selection.first.getY(),
                selection.first.getZ(), true, selection.second.getX(), selection.second.getY(),
                selection.second.getZ(), claimValid, roomValid, rooms));
    }

    private static boolean validClaim(ServerPlayer player, LandData data, Selection selection) {
        int sx = selection.sizeX(), sz = selection.sizeZ();
        if (sx < 5 || sz < 5 || sx > 80 || sz > 80) return false;
        if (data.claimsOf(player.getUUID()).size() >= 4) return false;
        if (!LandPermissions.canClaim(player, data, selection.minX(), selection.maxX(),
                selection.minZ(), selection.maxZ())) return false;
        for (Claim claim : data.claims) {
            if (selection.maxX() >= claim.minX && selection.minX() <= claim.maxX
                    && selection.maxZ() >= claim.minZ && selection.minZ() <= claim.maxZ) return false;
        }
        return true;
    }

    private static boolean validRoom(ServerPlayer player, LandData data, Selection selection) {
        int sx = selection.sizeX(), sy = selection.sizeY(), sz = selection.sizeZ();
        if (sx < 3 || sy < 3 || sz < 3 || sx > 25 || sy > 25 || sz > 25) return false;
        Claim claim = data.claimAt(selection.center().getX(), selection.center().getZ());
        if (claim == null || !claim.owner.equals(player.getUUID())) return false;
        // Комната не должна касаться границы привата.
        if (selection.minX() <= claim.minX || selection.maxX() >= claim.maxX
                || selection.minZ() <= claim.minZ || selection.maxZ() >= claim.maxZ) return false;
        if (data.roomsOf(claim.id).size() >= 8) return false;
        for (Room room : data.roomsOf(claim.id)) {
            if (selection.maxX() >= room.minX && selection.minX() <= room.maxX
                    && selection.maxY() >= room.minY && selection.minY() <= room.maxY
                    && selection.maxZ() >= room.minZ && selection.minZ() <= room.maxZ) return false;
        }
        return true;
    }

    public static Selection selection(Player player) {
        return SELECTIONS.get(player.getUUID());
    }

    public static void clear(Player player) {
        SELECTIONS.remove(player.getUUID());
        if (player instanceof ServerPlayer serverPlayer) {
            sendState(serverPlayer);
        }
    }

    public static final class Selection {
        public BlockPos first;
        public BlockPos second;

        public int minX() { return Math.min(first.getX(), second.getX()); }
        public int maxX() { return Math.max(first.getX(), second.getX()); }
        public int minY() { return Math.min(first.getY(), second.getY()); }
        public int maxY() { return Math.max(first.getY(), second.getY()); }
        public int minZ() { return Math.min(first.getZ(), second.getZ()); }
        public int maxZ() { return Math.max(first.getZ(), second.getZ()); }
        public int sizeX() { return maxX() - minX() + 1; }
        public int sizeY() { return maxY() - minY() + 1; }
        public int sizeZ() { return maxZ() - minZ() + 1; }
        public BlockPos center() { return new BlockPos((minX() + maxX()) / 2, (minY() + maxY()) / 2, (minZ() + maxZ()) / 2); }
    }
}
