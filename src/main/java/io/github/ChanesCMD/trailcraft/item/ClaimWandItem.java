package io.github.ChanesCMD.trailcraft.item;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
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

/** Жезл выделения: ПКМ — первый угол, Shift+ПКМ — второй. */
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
        Selection selection = SELECTIONS.computeIfAbsent(player.getUUID(), id -> new Selection());
        BlockPos pos = context.getClickedPos();
        if (player.isShiftKeyDown()) {
            selection.second = pos;
            player.displayClientMessage(Component.translatable("message.trailcraft.land.second",
                    pos.getX(), pos.getY(), pos.getZ()).withStyle(ChatFormatting.YELLOW), false);
        } else {
            selection.first = pos;
            player.displayClientMessage(Component.translatable("message.trailcraft.land.first",
                    pos.getX(), pos.getY(), pos.getZ()).withStyle(ChatFormatting.YELLOW), false);
        }
        if (selection.first != null && selection.second != null) {
            player.displayClientMessage(Component.translatable("message.trailcraft.land.selected",
                    selection.sizeX(), selection.sizeY(), selection.sizeZ()).withStyle(ChatFormatting.GREEN), false);
        }
        return InteractionResult.CONSUME;
    }

    public static Selection selection(Player player) {
        return SELECTIONS.get(player.getUUID());
    }

    public static void clear(Player player) {
        SELECTIONS.remove(player.getUUID());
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
