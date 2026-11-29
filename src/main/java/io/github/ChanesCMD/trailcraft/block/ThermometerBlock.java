package io.github.ChanesCMD.trailcraft.block;

import io.github.ChanesCMD.trailcraft.climate.Climate;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

import java.util.Locale;

/**
 * Стационарный градусник: ПКМ показывает точную температуру в этой точке —
 * воздух (сезон, высота, дождь) плюс тепло от огня рядом.
 */
public class ThermometerBlock extends Block {
    public ThermometerBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
                                              Player player, InteractionHand hand, BlockHitResult hit) {
        if (!level.isClientSide) {
            float temperature = Climate.air(level, pos) + Climate.heat(level, pos);
            player.sendSystemMessage(Component.translatable("message.trailcraft.thermometer",
                    String.format(Locale.ROOT, "%.1f", temperature)));
        }
        return ItemInteractionResult.sidedSuccess(level.isClientSide);
    }
}
