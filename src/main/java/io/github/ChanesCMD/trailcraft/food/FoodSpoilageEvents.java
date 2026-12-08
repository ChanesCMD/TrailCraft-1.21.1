package io.github.ChanesCMD.trailcraft.food;

import io.github.ChanesCMD.trailcraft.TrailCraft;
import io.github.ChanesCMD.trailcraft.init.ModComponents;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.living.LivingEntityUseItemEvent;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;
import net.neoforged.neoforge.event.entity.player.PlayerContainerEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/** Срок годности еды: абсолютные игровые дни, ленивые проверки, три стадии. */
@EventBusSubscriber(modid = TrailCraft.MODID)
public final class FoodSpoilageEvents {
    @SubscribeEvent
    public static void onCrafted(PlayerEvent.ItemCraftedEvent event) {
        if (!event.getEntity().level().isClientSide) {
            FoodShelfLife.ensure(event.getCrafting(), event.getEntity().level());
        }
    }

    @SubscribeEvent
    public static void onSmelted(PlayerEvent.ItemSmeltedEvent event) {
        if (!event.getEntity().level().isClientSide) {
            FoodShelfLife.ensure(event.getSmelting(), event.getEntity().level());
        }
    }

    @SubscribeEvent
    public static void onItemEntity(EntityJoinLevelEvent event) {
        if (event.getEntity() instanceof ItemEntity item && !event.getLevel().isClientSide) {
            FoodShelfLife.ensure(item.getItem(), event.getLevel());
        }
    }

    @SubscribeEvent
    public static void onContainerOpen(PlayerContainerEvent.Open event) {
        if (event.getEntity().level().isClientSide) {
            return;
        }
        for (var slot : event.getContainer().slots) {
            FoodShelfLife.ensure(slot.getItem(), event.getEntity().level());
        }
    }

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || player.tickCount % 20 != 0) {
            return;
        }
        for (ItemStack stack : player.getInventory().items) {
            FoodShelfLife.ensure(stack, player.serverLevel());
        }
        FoodShelfLife.ensure(player.getOffhandItem(), player.serverLevel());
    }

    @SubscribeEvent
    public static void onTooltip(ItemTooltipEvent event) {
        ItemStack stack = event.getItemStack();
        if (!FoodShelfLife.isFood(stack) || event.getEntity() == null) {
            return;
        }
        int day = FoodShelfLife.day(event.getEntity().level());
        FoodAge age = stack.get(ModComponents.FOOD_AGE.get());
        if (age == null) {
            age = FoodShelfLife.fresh(stack, day);
        }
        FoodAge.Stage stage = age.stage(day);
        if (stage == FoodAge.Stage.FRESH) {
            event.getToolTip().add(Component.translatable("tooltip.trailcraft.food.fresh",
                    age.daysLeft(day)).withStyle(ChatFormatting.GREEN));
        } else if (stage == FoodAge.Stage.STALE) {
            event.getToolTip().add(Component.translatable("tooltip.trailcraft.food.stale",
                    Math.max(0, age.effectiveStaleUntil() - day)).withStyle(ChatFormatting.YELLOW));
        } else {
            event.getToolTip().add(Component.translatable("tooltip.trailcraft.food.spoiled")
                    .withStyle(ChatFormatting.RED));
        }
    }

    @SubscribeEvent
    public static void onUseStart(LivingEntityUseItemEvent.Start event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }
        ItemStack stack = event.getItem();
        if (!FoodShelfLife.isFood(stack)) {
            return;
        }
        FoodShelfLife.ensure(stack, player.serverLevel());
        FoodAge age = stack.get(ModComponents.FOOD_AGE.get());
        if (age != null && age.stage(FoodShelfLife.day(player.serverLevel())) == FoodAge.Stage.SPOILED) {
            event.setCanceled(true);
            player.displayClientMessage(Component.translatable("message.trailcraft.food.spoiled"), true);
        }
    }

    @SubscribeEvent
    public static void onUseFinish(LivingEntityUseItemEvent.Finish event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }
        ItemStack stack = event.getItem();
        if (!FoodShelfLife.isFood(stack)) {
            return;
        }
        FoodAge age = stack.get(ModComponents.FOOD_AGE.get());
        if (age == null) {
            return;
        }
        int day = FoodShelfLife.day(player.serverLevel());
        if (age.stage(day) != FoodAge.Stage.STALE) {
            return;
        }
        FoodProperties food = stack.get(DataComponents.FOOD);
        if (food != null) {
            player.getFoodData().eat(-Math.max(1, food.nutrition() / 2), 0f);
        }
        if (player.getRandom().nextFloat() < 0.5f) {
            player.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 120, 0));
        }
        player.displayClientMessage(Component.translatable("message.trailcraft.food.stale"), true);
    }

    private FoodSpoilageEvents() {}
}
