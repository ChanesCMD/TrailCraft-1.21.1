package io.github.ChanesCMD.trailcraft.item;

import io.github.ChanesCMD.trailcraft.init.ModEntities;
import io.github.ChanesCMD.trailcraft.projectile.PebbleProjectile;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;

/**
 * Камешек: ПКМ — зарядка и бросок, как у лука, но полный заряд на треть короче (13 тиков вместо 20).
 * Присесть + ПКМ — поставить камешек блоком, как обычный BlockItem.
 */
public class PebbleItem extends BlockItem {
    /** Полный заряд: 2/3 от 20 тиков лука. */
    public static final int CHARGE_TICKS = 13;
    public static final int MIN_CHARGE = 3;
    public static final float MAX_DAMAGE = 2.0f;

    public PebbleItem(Block block, Properties properties) {
        super(block, properties);
    }

    @Override
    public int getUseDuration(ItemStack stack, LivingEntity entity) {
        return 72000;
    }

    @Override
    public UseAnim getUseAnimation(ItemStack stack) {
        return UseAnim.SPEAR;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        if (player.isShiftKeyDown()) {
            return super.use(level, player, hand);
        }
        player.startUsingItem(hand);
        return InteractionResultHolder.consume(player.getItemInHand(hand));
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Player player = context.getPlayer();
        if (player != null && player.isShiftKeyDown()) {
            return super.useOn(context);
        }
        if (player != null) {
            player.startUsingItem(context.getHand());
        }
        return InteractionResult.CONSUME;
    }

    @Override
    public void releaseUsing(ItemStack stack, Level level, LivingEntity entity, int timeLeft) {
        if (!(entity instanceof Player player)) {
            return;
        }
        int charge = getUseDuration(stack, entity) - timeLeft;
        if (charge < MIN_CHARGE) {
            return;
        }
        float power = Math.min(1.0f, charge / (float) CHARGE_TICKS);
        if (!level.isClientSide) {
            PebbleProjectile pebble = new PebbleProjectile(ModEntities.PEBBLE.get(), level);
            pebble.setItem(stack.copy());
            pebble.setOwner(player);
            pebble.setPos(player.getX(), player.getEyeY() - 0.15, player.getZ());
            pebble.setDamage(MAX_DAMAGE * power);
            pebble.shootFromRotation(player, player.getXRot(), player.getYRot(), 0.0f,
                    1.0f + 2.0f * power, 1.0f);
            level.addFreshEntity(pebble);
            level.playSound(null, player.getX(), player.getY(), player.getZ(),
                    SoundEvents.SNOWBALL_THROW, SoundSource.PLAYERS, 0.6f, 1.0f);
            if (!player.hasInfiniteMaterials()) {
                stack.shrink(1);
            }
            player.swing(contextHand(player), true);
        }
    }

    private static InteractionHand contextHand(Player player) {
        return player.getUsedItemHand();
    }
}
