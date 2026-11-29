package io.github.ChanesCMD.trailcraft.health;

import io.github.ChanesCMD.trailcraft.TrailCraft;
import net.minecraft.resources.ResourceLocation;import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingHealEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

import java.util.ArrayList;
import java.util.List;

import static io.github.ChanesCMD.trailcraft.health.BodyHealth.Part.*;

/** Распределение урона по частям тела и последствия (хромота, ползание). */
@EventBusSubscriber(modid = TrailCraft.MODID)
public final class BodyHealthEvents {
    private static final ResourceLocation ONE_LEG = ResourceLocation.fromNamespaceAndPath(TrailCraft.MODID, "one_leg");

    @SubscribeEvent
    public static void onDamage(LivingIncomingDamageEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }
        float amount = event.getAmount();
        if (amount <= 0f) {
            return;
        }
        event.setCanceled(true);
        DamageSource source = event.getSource();
        BodyHealthData data = BodyHealth.data(player);
        if (source.is(DamageTypes.FALL)) {
            damageFall(player, data, amount);
        } else if (source.is(DamageTypeTags.IS_FIRE) || source.is(DamageTypes.FREEZE)) {
            damageThermal(player, data, amount);
        } else {
            damage(data, TORSO, amount);
        }
        BodyHealth.applyHealth(player);
        float sum = 0f;
        for (float hp : data.hp) {
            sum += hp;
        }
        if (sum <= 0f) {
            player.die(source);
        }
        BodySync.send(player);
    }

    @SubscribeEvent
    public static void onHeal(LivingHealEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }
        BodyHealthData data = BodyHealth.data(player);
        if (player.getHealth() + event.getAmount() >= player.getMaxHealth()) {
            for (BodyHealth.Part part : BodyHealth.Part.values()) {
                int i = part.ordinal();
                if (data.cooldown[i] == 0) {
                    data.hp[i] = BodyHealth.MAX[i];
                }
            }
            BodySync.send(player);
            BodyHealth.applyHealth(player);
            return;
        }
        float totalMax = 0f;
        for (float max : BodyHealth.MAX) {
            totalMax += max;
        }
        for (BodyHealth.Part part : BodyHealth.Part.values()) {
            int i = part.ordinal();
            if (data.cooldown[i] > 0) {
                continue;
            }
            data.hp[i] = Math.min(BodyHealth.MAX[i],
                    data.hp[i] + event.getAmount() * BodyHealth.MAX[i] / totalMax);
        }
        BodySync.send(player);
        BodyHealth.applyHealth(player);
    }

    @SubscribeEvent
    public static void onTick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || player.level().isClientSide) {
            return;
        }
        BodyHealthData data = BodyHealth.data(player);
        boolean left = data.hp[LEFT_LEG.ordinal()] <= 0f;
        boolean right = data.hp[RIGHT_LEG.ordinal()] <= 0f;
        boolean both = left && right;
        boolean one = left ^ right;

        // КД восстановления: тикает на сервере; после 90 с часть снова можно лечить.
        boolean cooldownChanged = false;
        for (int i = 0; i < data.cooldown.length; i++) {
            if (data.cooldown[i] > 0) {
                data.cooldown[i]--;
                cooldownChanged = true;
                if (data.cooldown[i] == 0 && data.hp[i] <= 0f) {
                    // После КД часть встаёт с 1 HP, а не с полным запасом.
                    data.hp[i] = 1f;
                    BodyHealth.applyHealth(player);
                }
            }
        }
        if (cooldownChanged && player.tickCount % 20 == 0) {
            BodySync.send(player);
        }

        // Обе ноги — принудительное ползание; одна — замедление без эффекта Slow.
        if (both) {
            player.setForcedPose(Pose.SWIMMING);
            player.setPose(Pose.SWIMMING);
        } else {
            player.setForcedPose(null);
        }
        AttributeInstance speed = player.getAttribute(Attributes.MOVEMENT_SPEED);
        if (speed != null) {
            boolean has = speed.hasModifier(ONE_LEG);
            if (one && !has) {
                speed.addTransientModifier(new AttributeModifier(ONE_LEG, -0.35,
                        AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
            } else if (!one && has) {
                speed.removeModifier(ONE_LEG);
            }
        }
    }

    private static void damageFall(Player player, BodyHealthData data, float amount) {
        float remaining = amount;
        while (remaining > 0.001f) {
            BodyHealth.Part leg = player.getRandom().nextBoolean() ? LEFT_LEG : RIGHT_LEG;
            if (data.hp[leg.ordinal()] <= 0f) {
                BodyHealth.Part other = leg == LEFT_LEG ? RIGHT_LEG : LEFT_LEG;
                if (data.hp[other.ordinal()] > 0f) {
                    leg = other;
                } else if (data.hp[TORSO.ordinal()] > 0f) {
                    leg = TORSO;
                } else {
                    break;
                }
            }
            float step = Math.min(1f, remaining);
            damage(data, leg, step);
            remaining -= step;
        }
    }

    private static void damageThermal(Player player, BodyHealthData data, float amount) {
        List<BodyHealth.Part> unprotected = new ArrayList<>();
        if (player.getItemBySlot(EquipmentSlot.HEAD).isEmpty()) {
            unprotected.add(HEAD);
        }
        boolean chest = !player.getItemBySlot(EquipmentSlot.CHEST).isEmpty();
        if (!chest) {
            unprotected.add(TORSO);
            unprotected.add(LEFT_ARM);
            unprotected.add(RIGHT_ARM);
        }
        boolean legs = !player.getItemBySlot(EquipmentSlot.LEGS).isEmpty()
                || !player.getItemBySlot(EquipmentSlot.FEET).isEmpty();
        if (!legs) {
            unprotected.add(LEFT_LEG);
            unprotected.add(RIGHT_LEG);
        }
        if (unprotected.isEmpty()) {
            return;
        }
        float remaining = amount;
        while (remaining > 0.001f) {
            BodyHealth.Part part = unprotected.get(player.getRandom().nextInt(unprotected.size()));
            float step = Math.min(1f, remaining);
            damage(data, part, step);
            remaining -= step;
        }
    }

    /** Наносит урон части и, если она только что уничтожена, запускает 90-секундный КД. */
    private static void damage(BodyHealthData data, BodyHealth.Part part, float amount) {
        int i = part.ordinal();
        if (data.hp[i] <= 0f) {
            return;
        }
        data.hp[i] = Math.max(0f, data.hp[i] - amount);
        if (data.hp[i] <= 0f) {
            data.cooldown[i] = BodyHealth.DESTROY_COOLDOWN;
        }
    }

    private BodyHealthEvents() {}
}
