package io.github.ChanesCMD.trailcraft.climate;

import io.github.ChanesCMD.trailcraft.TrailCraft;
import io.github.ChanesCMD.trailcraft.health.BodyHealthEvents;
import io.github.ChanesCMD.trailcraft.init.ModAttachments;
import io.github.ChanesCMD.trailcraft.init.ModEffects;
import io.github.ChanesCMD.trailcraft.init.ModTags;
import io.github.ChanesCMD.trailcraft.inventory.PlayerSlots;
import io.github.ChanesCMD.trailcraft.item.HeatClothingItem;
import io.github.ChanesCMD.trailcraft.item.WarmClothingItem;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;
import net.neoforged.neoforge.event.level.block.CropGrowEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

import java.util.Map;
import java.util.WeakHashMap;

/**
 * Жара и холод игрока. Тело делится на четыре зоны: голова, торс с руками, ноги и ступни.
 * Каждая зона считает свою температуру; HUD показывает самую крайнюю по модулю зону (холодную или горячую),
 * а замерзание и тепловой удар проверяются по самой холодной и самой горячей зоне соответственно.
 */
@EventBusSubscriber(modid = TrailCraft.MODID)
public final class ClimateEvents {
    /** Ниже этой температуры (холоднейшая зона, °C) игрок мёрзнет. */
    public static final float COLD_LIMIT = 0f;
    /** Выше этой температуры (самая горячая зона, °C) начинается тепловой удар. */
    public static final float HEAT_LIMIT = 40f;
    /** Тепло чужой вещи из тэга #trailcraft:warm_clothing. */
    public static final int OTHER_CLOTHING_WARMTH = 3;
    /** Горящий игрок сам греет себя на 8 °C; вместе с огнём/лавой не выше MAX_HEAT. */
    public static final float BURNING_HEAT = 8f;
    /** Защита от жары включается, только если температура воздуха выше 24 °C. */
    public static final float HEAT_PROTECTION_AIR_MIN = 24f;
    /** И не опускает зону ниже 24 °C. */
    public static final float HEAT_PROTECTION_FLOOR = 24f;
    /** На сколько градусов недостаток тепла ускоряет замерзание на 1 тик. */
    public static final float DEGREES_PER_RATE = 8f;
    /** Прыжок в спринте греет на 2 °C. */
    public static final float SPRINT_JUMP_HEAT = 2f;
    /** Погружение в воду охлаждает на 10 °C. */
    public static final float WATER_COOLING = 10f;
    /** «Освежение» охлаждает на 5 °C, но не ниже порога REFRESHMENT_THRESHOLD. */
    public static final float REFRESHMENT_COOLING = 5f;
    public static final float REFRESHMENT_THRESHOLD = 28f;
    public static final int REFRESHMENT_DURATION = 2400;
    /** Раз в 2 с урон босым ногам на раскалённой земле. */
    public static final int HOT_GROUND_PERIOD = 40;
    /** Раз в 2 с урон теплового удара. */
    public static final int HEAT_DAMAGE_PERIOD = 40;

    /** Недостаток тепла у игрока (°C), пересчитывается раз в секунду. */
    private static final Map<Player, Float> DEFICIT = new WeakHashMap<>();

    private ClimateEvents() {}

    /**
     * «Самая крайняя» зона с одеждой: максимальный модуль температуры, но без модуля в ответе.
     * При холоде это самая незащищённая от холода часть, при жаре — самая горячая.
     */
    public static float inner(Player player) {
        return extreme(localTemperatures(player, true));
    }

    /** Внешняя температура без одежды (все зоны без неё одинаковы). */
    public static float outer(Player player) {
        return extreme(localTemperatures(player, false));
    }

    /** Совместимость: ощущаемая температура с одеждой (самая крайняя по модулю зона). */
    public static float felt(Player player) {
        return inner(player);
    }

    /** Самая холодная зона с одеждой. */
    public static float coldest(Player player) {
        return min(localTemperatures(player, true));
    }

    /** Самая горячая зона с одеждой. */
    public static float hottest(Player player) {
        return max(localTemperatures(player, true));
    }

    /**
     * Температуры четырёх зон. Окружение общее; тёплая одежда греет свою зону,
     * лёгкая одежда охлаждает зоны (только при воздухе > 24 °C и не ниже 24 °C),
     * «Освежение» действует на каждую зону отдельно по формуле
     * T' = T - min(5, max(0, T - 28)).
     */
    public static float[] localTemperatures(Player player, boolean withClothing) {
        Level level = player.level();
        BlockPos pos = player.blockPosition();
        float air = Climate.air(level, pos);
        float fire = Math.min(Climate.MAX_HEAT, Climate.heat(level, pos) + (player.isOnFire() ? BURNING_HEAT : 0f));
        float activity = player.isSprinting() && !player.onGround() ? SPRINT_JUMP_HEAT : 0f;
        float base = air + fire + activity - (player.isInWater() ? WATER_COOLING : 0f);
        float[] result = {base, base, base, base};
        if (withClothing) {
            addWarmth(player, result);
            if (air > HEAT_PROTECTION_AIR_MIN) {
                applyHeatProtection(player, result);
            }
        }
        if (player.hasEffect(ModEffects.REFRESHMENT)) {
            for (int i = 0; i < result.length; i++) {
                float over = result[i] - REFRESHMENT_THRESHOLD;
                if (over > 0) {
                    result[i] -= Math.min(REFRESHMENT_COOLING, over);
                }
            }
        }
        return result;
    }

    private static void addWarmth(Player player, float[] result) {
        PlayerSlots slots = player.getData(ModAttachments.PLAYER_SLOTS);
        for (int i = 0; i < 4; i++) {
            ItemStack stack = slots.getStackInSlot(PlayerSlots.WARMTH + i);
            if (stack.getItem() instanceof WarmClothingItem clothing) {
                result[i] += clothing.warmth();
            } else if (stack.is(PlayerSlots.WARM_CLOTHING)) {
                result[i] += OTHER_CLOTHING_WARMTH;
            }
        }
    }

    private static void applyHeatProtection(Player player, float[] result) {
        PlayerSlots slots = player.getData(ModAttachments.PLAYER_SLOTS);
        float[] protection = new float[4];
        for (int i = 0; i < 4; i++) {
            ItemStack stack = slots.getStackInSlot(PlayerSlots.WARMTH + i);
            if (stack.getItem() instanceof HeatClothingItem clothing) {
                for (int zone = 0; zone < 4; zone++) {
                    protection[zone] += clothing.protectionFor(zone);
                }
            }
        }
        for (int zone = 0; zone < 4; zone++) {
            if (protection[zone] > 0 && result[zone] > HEAT_PROTECTION_FLOOR) {
                result[zone] = Math.max(HEAT_PROTECTION_FLOOR, result[zone] - protection[zone]);
            }
        }
    }

    private static float min(float[] values) {
        float result = values[0];
        for (int i = 1; i < values.length; i++) {
            result = Math.min(result, values[i]);
        }
        return result;
    }

    private static float max(float[] values) {
        float result = values[0];
        for (int i = 1; i < values.length; i++) {
            result = Math.max(result, values[i]);
        }
        return result;
    }

    private static float extreme(float[] values) {
        float result = values[0];
        for (int i = 1; i < values.length; i++) {
            if (Math.abs(values[i]) > Math.abs(result)) {
                result = values[i];
            }
        }
        return result;
    }

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        Player player = event.getEntity();
        if (player.level().isClientSide || player.isCreative() || player.isSpectator()) {
            return;
        }
        float[] local = localTemperatures(player, true);
        float coldest = min(local), hottest = max(local);
        if (player.tickCount % 20 == 0) {
            DEFICIT.put(player, COLD_LIMIT - coldest);
        }
        float deficit = DEFICIT.getOrDefault(player, 0f);
        if (deficit > 0) {
            // Ванильный счётчик инея сам убывает на 2 за тик; держим чуть выше порога «замёрз»,
            // чтобы шёл урон. Чем холоднее, тем быстрее.
            int rate = 1 + (int) (deficit / DEGREES_PER_RATE);
            int max = player.getTicksRequiredToFreeze() + 2;
            player.setTicksFrozen(Math.min(max, player.getTicksFrozen() + 2 + rate));
        }
        // Тепловой удар — по самой горячей зоне, а не по средней.
        if (player.tickCount % HEAT_DAMAGE_PERIOD == 0 && hottest > HEAT_LIMIT
                && !player.hasEffect(MobEffects.FIRE_RESISTANCE)) {
            player.hurt(player.damageSources().source(BodyHealthEvents.CLIMATE_HEAT), 1f);
        }
        // Босые ноги на раскалённой земле: воздух выше +40 °C; любая обувь защищает.
        if (player.tickCount % HOT_GROUND_PERIOD == 0 && player.onGround() && !hasFootwear(player)
                && Climate.air(player.level(), player.blockPosition()) > HEAT_LIMIT
                && player.level().getBlockState(player.blockPosition().below()).is(ModTags.HOT_GROUND)
                && !player.hasEffect(MobEffects.FIRE_RESISTANCE)) {
            BodyHealthEvents.damageHotGround((ServerPlayer) player, 1f);
        }
    }

    private static boolean hasFootwear(Player player) {
        PlayerSlots slots = player.getData(ModAttachments.PLAYER_SLOTS);
        return !slots.getStackInSlot(PlayerSlots.WARMTH + 3).isEmpty()
                || !player.getItemBySlot(EquipmentSlot.FEET).isEmpty();
    }

    @SubscribeEvent
    public static void onCropGrow(CropGrowEvent.Pre event) {
        if (event.getLevel() instanceof Level level && !CropClimate.canGrow(level, event.getPos(), event.getState().getBlock())) {
            event.setResult(CropGrowEvent.Pre.Result.DO_NOT_GROW);
        }
    }

    @SubscribeEvent
    public static void onTooltip(ItemTooltipEvent event) {
        CropClimate.Range range = CropClimate.of(event.getItemStack().getItem());
        if (range != null) {
            event.getToolTip().add(Component.translatable("tooltip.trailcraft.crop_temperature", range.min(), range.max())
                    .withStyle(ChatFormatting.GRAY));
        }
    }
}
