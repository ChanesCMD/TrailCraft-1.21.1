package io.github.ChanesCMD.trailcraft.health;

import io.github.ChanesCMD.trailcraft.TrailCraft;
import io.github.ChanesCMD.trailcraft.init.ModTags;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

/**
 * Потеря рук: левая (offhand) не работает, но предмет держит; правая — из хотбара
 * можно использовать только еду и медицину.
 */
@EventBusSubscriber(modid = TrailCraft.MODID)
public final class BodyUseEvents {
    @SubscribeEvent
    public static void onRightClickItem(PlayerInteractEvent.RightClickItem event) {
        if (blocked(event.getEntity(), event.getHand(), event.getItemStack())) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
        if (blocked(event.getEntity(), event.getHand(), event.getItemStack())) {
            event.setCanceled(true);
        }
    }

    private static boolean blocked(Player player, InteractionHand hand, ItemStack stack) {
        if (player.level().isClientSide) {
            return false;
        }
        if (hand == InteractionHand.OFF_HAND && BodyHealth.isDestroyed(player, BodyHealth.Part.LEFT_ARM)) {
            return true;
        }
        return hand == InteractionHand.MAIN_HAND
                && BodyHealth.isDestroyed(player, BodyHealth.Part.RIGHT_ARM)
                && !allowed(stack);
    }

    private static boolean allowed(ItemStack stack) {
        return stack.has(DataComponents.FOOD) || stack.is(ModTags.MEDICINE);
    }

    private BodyUseEvents() {}
}
