package io.github.ChanesCMD.trailcraft.smelting;

import io.github.ChanesCMD.trailcraft.TrailCraft;
import io.github.ChanesCMD.trailcraft.init.ModSmelting;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/**
 * Жар форм и заготовок: предметы остывают сами (как кувшин), а горячие формы/заготовки нельзя держать
 * без щипцов в другой руке. Щипцы тратят 1 прочности в секунду такого удержания.
 */
@EventBusSubscriber(modid = TrailCraft.MODID)
public final class HeatEvents {
    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }
        if (player.level().getGameTime() % JugItem.COOL_EVERY == 0) {
            boolean changed = false;
            for (ItemStack stack : player.getInventory().items) {
                changed |= cool(stack);
            }
            for (ItemStack stack : player.getInventory().armor) {
                changed |= cool(stack);
            }
            for (ItemStack stack : player.getInventory().offhand) {
                changed |= cool(stack);
            }
            if (changed) {
                player.getInventory().setChanged();
            }
        }
        if (!player.isCreative() && !player.isSpectator()) {
            handleHotHands(player);
        }
    }

    /** Формы и заготовки в инвентаре остывают; сам кувшин остывает в JugItem.inventoryTick. */
    private static boolean cool(ItemStack stack) {
        return !stack.is(ModSmelting.JUG.get()) && JugItem.cool(stack);
    }

    private static void handleHotHands(ServerPlayer player) {
        boolean second = player.tickCount % JugItem.COOL_EVERY == 0;
        for (InteractionHand hand : InteractionHand.values()) {
            ItemStack stack = player.getItemInHand(hand);
            if (!isHotObject(stack)) {
                continue;
            }
            InteractionHand other = hand == InteractionHand.MAIN_HAND ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND;
            ItemStack otherStack = player.getItemInHand(other);
            if (otherStack.is(ModSmelting.TONGS.get())) {
                if (second) {
                    EquipmentSlot slot = other == InteractionHand.MAIN_HAND ? EquipmentSlot.MAINHAND : EquipmentSlot.OFFHAND;
                    otherStack.hurtAndBreak(1, player, slot);
                }
            } else {
                dropHot(player, hand);
            }
        }
    }

    private static boolean isHotObject(ItemStack stack) {
        return !stack.isEmpty() && !stack.is(ModSmelting.JUG.get()) && JugItem.isHot(stack);
    }

    private static void dropHot(ServerPlayer player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (stack.isEmpty()) {
            return;
        }
        ItemStack dropped = stack.copy();
        player.setItemInHand(hand, ItemStack.EMPTY);
        player.drop(dropped, false);
        player.hurt(player.damageSources().hotFloor(), 1f);
        player.displayClientMessage(Component.translatable("gui.trailcraft.hot_tongs"), true);
        player.level().playSound(null, player.blockPosition(), SoundEvents.FIRE_EXTINGUISH, SoundSource.PLAYERS, 0.6f, 1.2f);
    }

    /** Горячие предметы на земле тоже должны остывать. */
    @SubscribeEvent
    public static void onEntityTick(EntityTickEvent.Post event) {
        if (!(event.getEntity() instanceof ItemEntity item) || item.level().isClientSide
                || item.level().getGameTime() % JugItem.COOL_EVERY != 0) {
            return;
        }
        ItemStack stack = item.getItem();
        if (JugItem.cool(stack)) {
            item.setItem(stack);
        }
    }

    @SubscribeEvent
    public static void onTooltip(ItemTooltipEvent event) {
        ItemStack stack = event.getItemStack();
        if (stack.is(ModSmelting.JUG.get())) {
            return;
        }
        int heat = JugItem.heat(stack);
        if (heat <= 0) {
            return;
        }
        event.getToolTip().add(Component.translatable("tooltip.trailcraft.item_heat", heat)
                .withStyle(ChatFormatting.GOLD));
        if (JugItem.isHot(stack)) {
            event.getToolTip().add(Component.translatable("tooltip.trailcraft.item_hot")
                    .withStyle(ChatFormatting.RED));
        }
    }

    private HeatEvents() {}
}
