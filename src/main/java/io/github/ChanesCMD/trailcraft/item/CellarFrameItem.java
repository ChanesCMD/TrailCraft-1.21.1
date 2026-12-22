package io.github.ChanesCMD.trailcraft.item;

import io.github.ChanesCMD.trailcraft.block.CellarWallEarthBlock;
import io.github.ChanesCMD.trailcraft.block.TurfBlock;
import io.github.ChanesCMD.trailcraft.block.entity.CellarWallEarthBlockEntity;
import io.github.ChanesCMD.trailcraft.init.ModBlocks;
import io.github.ChanesCMD.trailcraft.init.ModTags;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;

import java.util.List;

/**
 * Обрешётка подвала: ПКМ по любой почве (в том числе дёрну) превращает её в землю
 * в обрешётке, сохраняя текстуру голой почвы под рамкой.
 */
public class CellarFrameItem extends Item {
    public CellarFrameItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        BlockState target = level.getBlockState(pos);
        if (!(target.is(ModTags.COLLAPSIBLE_SOILS) || target.is(BlockTags.DIRT))
                || target.getBlock() instanceof CellarWallEarthBlock) {
            return InteractionResult.PASS;
        }
        if (!level.isClientSide) {
            Block source = TurfBlock.bareSoil(target);
            level.setBlock(pos, ModBlocks.CELLAR_WALL_EARTH.get().defaultBlockState(), Block.UPDATE_ALL);
            if (level.getBlockEntity(pos) instanceof CellarWallEarthBlockEntity be) {
                be.setSource(source);
            }
            Player player = context.getPlayer();
            if (player != null && !player.getAbilities().instabuild) {
                context.getItemInHand().shrink(1);
            }
            level.playSound(null, pos, SoundType.WOOD.getPlaceSound(), SoundSource.BLOCKS, 0.8f, 1f);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.trailcraft.cellar_frame").withStyle(ChatFormatting.GRAY));
    }
}
