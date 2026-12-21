package io.github.ChanesCMD.trailcraft.smelting;

import io.github.ChanesCMD.trailcraft.init.ModSmelting;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

import java.util.List;

/**
 * Щипцы: горячие формы и заготовки можно держать в руке только тогда, когда в другой руке щипцы.
 * Прочности хватает на 5 минут удержания горячего (300 секунд, по 1 прочности в секунду).
 */
public class TongsItem extends Item {
    public static final int DURABILITY = 300;

    public TongsItem(Properties properties) {
        super(properties);
    }

    /** Защищают ли щипцы в другой руке от горячего предмета в этой руке. */
    public static boolean protects(Player player, InteractionHand hotHand) {
        ItemStack other = hotHand == InteractionHand.MAIN_HAND ? player.getOffhandItem() : player.getMainHandItem();
        return other.is(ModSmelting.TONGS.get());
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.trailcraft.tongs").withStyle(ChatFormatting.GRAY));
    }
}
