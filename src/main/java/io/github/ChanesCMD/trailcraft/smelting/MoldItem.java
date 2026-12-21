package io.github.ChanesCMD.trailcraft.smelting;

import io.github.ChanesCMD.trailcraft.init.ModComponents;
import io.github.ChanesCMD.trailcraft.smelting.Smelting.Metal;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;

import java.util.List;

/**
 * Обожжённая форма (Mold). Пустую кладут в слот формы в окне кувшина с жидким металлом — металл заливается
 * (компонент trailcraft:cast) и форма забирает жар кувшина; ПКМ залитой формой — достать слиток или головку,
 * заготовка получает жар формы. Горячую форму или заготовку держат только щипцами в другой руке.
 */
public class MoldItem extends Item {
    public final Mold mold;

    public MoldItem(Mold mold, Properties properties) {
        super(properties);
        this.mold = mold;
    }

    public static Metal cast(ItemStack stack) {
        return stack.get(ModComponents.CAST.get());
    }

    /**
     * ПКМ по залитой форме с блоком перед глазами: забираем отливку до того, как блок обработает свой ПКМ
     * (иначе сундук/верстак/печь «съедали» бы клик, и заготовка не появлялась в инвентаре).
     */
    @Override
    public InteractionResult onItemUseFirst(ItemStack stack, UseOnContext context) {
        Player player = context.getPlayer();
        if (player == null || cast(stack) == null) {
            return InteractionResult.PASS;
        }
        if (!canUse(stack, player, context.getHand())) {
            return InteractionResult.FAIL;
        }
        if (context.getLevel().isClientSide) {
            return InteractionResult.SUCCESS;
        }
        return extract(stack, player, context.getLevel()) ? InteractionResult.SUCCESS : InteractionResult.FAIL;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (cast(stack) == null) {
            return InteractionResultHolder.pass(stack);
        }
        if (!canUse(stack, player, hand)) {
            return InteractionResultHolder.fail(stack);
        }
        if (!level.isClientSide && !extract(stack, player, level)) {
            return InteractionResultHolder.fail(stack);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    /** Проверяет, что из формы вообще что-то выйдет и что горячую форму есть чем держать. */
    private boolean canUse(ItemStack stack, Player player, InteractionHand hand) {
        Metal metal = cast(stack);
        if (metal == null || mold.result(metal).isEmpty()) {
            return false;
        }
        return !JugItem.isHot(stack) || player.isCreative() || player.isSpectator() || TongsItem.protects(player, hand);
    }

    /** Сервер: вынимает отливку, переносит на неё жар формы и с шансом 10 % оставляет пустую форму. */
    private boolean extract(ItemStack stack, Player player, Level level) {
        Metal metal = cast(stack);
        if (metal == null) {
            return false;
        }
        ItemStack result = mold.result(metal);
        if (result.isEmpty()) {
            return false;
        }
        JugItem.setHeat(result, JugItem.heat(stack));
        // 10% — форма уцелела и остаётся пустой; иначе форма ломается.
        boolean keepMold = player.getRandom().nextFloat() < 0.1f;
        if (stack.getCount() > 1) {
            stack.shrink(1);
            give(player, result);
            if (keepMold) {
                ItemStack empty = stack.copyWithCount(1);
                empty.remove(ModComponents.CAST.get());
                give(player, empty);
            }
        } else {
            if (keepMold) {
                stack.remove(ModComponents.CAST.get());
            } else {
                stack.shrink(1);
            }
            give(player, result);
        }
        level.playSound(null, player.blockPosition(), SoundEvents.DECORATED_POT_BREAK, SoundSource.PLAYERS, 0.6f, 1.4f);
        return true;
    }

    private static void give(Player player, ItemStack stack) {
        if (!player.getInventory().add(stack)) {
            player.drop(stack, false);
            player.displayClientMessage(Component.translatable("gui.trailcraft.inventory_full"), true);
        }
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        Metal metal = cast(stack);
        if (metal != null) {
            tooltip.add(Component.translatable("tooltip.trailcraft.mold.cast", Component.translatable(metal.nameKey()))
                    .withStyle(ChatFormatting.GOLD));
            tooltip.add(Component.translatable("tooltip.trailcraft.mold.take").withStyle(ChatFormatting.GRAY));
        } else {
            tooltip.add(Component.translatable("tooltip.trailcraft.mold.empty").withStyle(ChatFormatting.GRAY));
        }
    }
}
