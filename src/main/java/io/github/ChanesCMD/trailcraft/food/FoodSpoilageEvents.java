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
import net.minecraft.world.food.FoodConstants;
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

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Срок годности еды: абсолютные игровые дни, ленивые проверки, три стадии.
 * Залежалая еда даёт половину питания с шансом тошноты, испорченную всё же можно съесть — она оставляет
 * только четверть питания и может отравить или вызвать тошноту.
 */
@EventBusSubscriber(modid = TrailCraft.MODID)
public final class FoodSpoilageEvents {
    /** Питание и сытость до того, как обычный проход еды уже добавил своё (нужно, чтобы испорченная еда не отняла лишнего). */
    private record FoodSnapshot(int foodLevel, float saturation) {}

    private static final Map<UUID, FoodSnapshot> SPOILED_USE = new HashMap<>();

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
            SPOILED_USE.put(player.getUUID(), new FoodSnapshot(
                    player.getFoodData().getFoodLevel(), player.getFoodData().getSaturationLevel()));
        } else {
            SPOILED_USE.remove(player.getUUID());
        }
    }

    @SubscribeEvent
    public static void onUseStop(LivingEntityUseItemEvent.Stop event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            SPOILED_USE.remove(player.getUUID());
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
            SPOILED_USE.remove(player.getUUID());
            return;
        }
        int day = FoodShelfLife.day(player.serverLevel());
        FoodAge.Stage stage = age.stage(day);
        FoodSnapshot snapshot = SPOILED_USE.remove(player.getUUID());
        if (stage == FoodAge.Stage.SPOILED) {
            finishSpoiled(player, stack, snapshot);
            return;
        }
        if (stage != FoodAge.Stage.STALE) {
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

    /** Обычный проход уже добавил питание; откатываем его до четверти и добавляем последствия. */
    private static void finishSpoiled(ServerPlayer player, ItemStack stack, FoodSnapshot snapshot) {
        FoodProperties food = stack.get(DataComponents.FOOD);
        if (food != null) {
            if (snapshot == null) {
                snapshot = new FoodSnapshot(
                        Math.max(0, player.getFoodData().getFoodLevel() - food.nutrition()),
                        Math.max(0f, player.getFoodData().getSaturationLevel()
                                - FoodConstants.saturationByModifier(food.nutrition(), food.saturation())));
            }
            int kept = Math.min(food.nutrition(), Math.max(1, food.nutrition() / 4));
            int level = Math.min(FoodConstants.MAX_FOOD, snapshot.foodLevel() + kept);
            player.getFoodData().setFoodLevel(level);
            player.getFoodData().setSaturation(Math.min(level,
                    snapshot.saturation() + FoodConstants.saturationByModifier(kept, food.saturation())));
        }
        if (player.getRandom().nextFloat() < 0.5f) {
            player.addEffect(new MobEffectInstance(MobEffects.POISON, 100, 0));
        }
        if (player.getRandom().nextFloat() < 0.5f) {
            player.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 200, 0));
        }
        player.displayClientMessage(Component.translatable("message.trailcraft.food.spoiled"), true);
    }

    private FoodSpoilageEvents() {}
}
