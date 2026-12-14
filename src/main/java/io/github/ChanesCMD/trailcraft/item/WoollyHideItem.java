package io.github.ChanesCMD.trailcraft.item;

import io.github.ChanesCMD.trailcraft.init.ModItems;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import java.util.List;

/**
 * Шерстяная шкура (овца, коза): с неё срезают шерсть — ПКМ ножницами (своими кремнёвыми или ванильными) даёт 1–3
 * шерсти, ножом — 1; шкура становится обычной сырой (её уже скоблят и дубят), инструмент теряет 1 прочности.
 * Ножницы, которыми стригут живую овцу, сюда тоже подходят — см. TrailSheep.
 */
public class WoollyHideItem extends Item {
    public WoollyHideItem(Properties properties) {
        super(properties);
    }

    private static InteractionHand other(InteractionHand hand) {
        return hand == InteractionHand.MAIN_HAND ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack hide = player.getItemInHand(hand);
        ItemStack tool = player.getItemInHand(other(hand));
        boolean shears = tool.is(Items.SHEARS) || tool.is(ModItems.FLINT_SHEARS.get());
        boolean knife = tool.getItem() instanceof KnifeItem;
        if (!shears && !knife) {
            return InteractionResultHolder.pass(hide);
        }
        if (!level.isClientSide) {
            int wool = shears ? 1 + player.getRandom().nextInt(3) : 1;
            if (!player.getAbilities().instabuild) {
                EquipmentSlot slot = other(hand) == InteractionHand.MAIN_HAND ? EquipmentSlot.MAINHAND : EquipmentSlot.OFFHAND;
                tool.hurtAndBreak(1, player, slot);
                if (hide.getCount() > 1) {
                    hide.shrink(1);
                    give(player, new ItemStack(ModItems.RAW_HIDE.get()));
                } else {
                    // последняя шкура: сырую кладём прямо в руку. Если отдать её через инвентарь,
                    // она попадёт в только что освобождённый слот, а ServerPlayerGameMode обнулит его после use().
                    player.setItemInHand(hand, new ItemStack(ModItems.RAW_HIDE.get()));
                }
            } else {
                give(player, new ItemStack(ModItems.RAW_HIDE.get()));
            }
            give(player, new ItemStack(ModItems.WOOL.get(), wool));
            level.playSound(null, player.blockPosition(), SoundEvents.SHEEP_SHEAR, SoundSource.PLAYERS, 0.8f, 1.1f);
            player.swing(hand, true);
        }
        return InteractionResultHolder.sidedSuccess(hide, level.isClientSide);
    }

    private static void give(Player player, ItemStack stack) {
        if (!player.getInventory().add(stack)) {
            player.drop(stack, false);
        }
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.trailcraft.woolly_hide").withStyle(ChatFormatting.GRAY));
    }
}
