package io.github.ChanesCMD.trailcraft.health;

import io.github.ChanesCMD.trailcraft.TrailCraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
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

/**
 * Распределение урона по частям тела. Тело — ванильные 20 HP: падение сначала съедает ноги,
 * остаток идёт в тело; потеря головы отнимает 10 HP тела за тик, потеря конечности — 1 HP в секунду.
 */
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
            damageFall(player, data, amount, source);
        } else if (source.is(DamageTypeTags.IS_FIRE) || source.is(DamageTypes.FREEZE)) {
            damageThermal(player, data, amount, source);
        } else {
            damageBody(player, amount, source);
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
                if (part != TORSO && data.cooldown[i] == 0) {
                    data.hp[i] = BodyHealth.MAX[i];
                }
            }
            BodySync.send(player);
            return;
        }
        float totalMax = 0f;
        for (int i = 0; i < BodyHealth.MAX.length; i++) {
            if (i != TORSO.ordinal()) {
                totalMax += BodyHealth.MAX[i];
            }
        }
        for (BodyHealth.Part part : BodyHealth.Part.values()) {
            int i = part.ordinal();
            if (part == TORSO || data.cooldown[i] > 0) {
                continue;
            }
            data.hp[i] = Math.min(BodyHealth.MAX[i],
                    data.hp[i] + event.getAmount() * BodyHealth.MAX[i] / totalMax);
        }
        BodySync.send(player);
    }

    @SubscribeEvent
    public static void onTick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || player.level().isClientSide) {
            return;
        }
        BodyHealthData data = BodyHealth.data(player);

        // КД восстановления: 90 секунд, после — часть встаёт с 1 HP.
        boolean cooldownChanged = false;
        for (int i = 0; i < data.cooldown.length; i++) {
            if (data.cooldown[i] > 0) {
                data.cooldown[i]--;
                cooldownChanged = true;
                if (data.cooldown[i] == 0 && data.hp[i] <= 0f) {
                    data.hp[i] = 1f;
                }
            }
        }
        if (cooldownChanged && player.tickCount % 20 == 0) {
            BodySync.send(player);
        }

        // Тело теряет HP от уничтоженных частей: голова — 10 за тик, каждая конечность — 1 в секунду.
        float health = player.getHealth();
        if (data.hp[HEAD.ordinal()] <= 0f) {
            health -= 10f;
        }
        if (player.tickCount % 20 == 0) {
            for (BodyHealth.Part part : new BodyHealth.Part[]{LEFT_ARM, RIGHT_ARM, LEFT_LEG, RIGHT_LEG}) {
                if (data.hp[part.ordinal()] <= 0f) {
                    health -= 1f;
                }
            }
        }
        if (health <= 0f) {
            player.setHealth(0f);
            player.die(player.damageSources().generic());
            return;
        }
        if (health < player.getHealth()) {
            player.setHealth(health);
        }

        boolean left = data.hp[LEFT_LEG.ordinal()] <= 0f;
        boolean right = data.hp[RIGHT_LEG.ordinal()] <= 0f;
        boolean both = left && right;
        boolean one = left ^ right;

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

    private static void damageFall(ServerPlayer player, BodyHealthData data, float amount, DamageSource source) {
        float remaining = amount;
        while (remaining > 0.001f) {
            BodyHealth.Part leg = player.getRandom().nextBoolean() ? LEFT_LEG : RIGHT_LEG;
            if (data.hp[leg.ordinal()] <= 0f) {
                BodyHealth.Part other = leg == LEFT_LEG ? RIGHT_LEG : LEFT_LEG;
                if (data.hp[other.ordinal()] > 0f) {
                    leg = other;
                } else {
                    break;
                }
            }
            float step = Math.min(1f, Math.min(remaining, data.hp[leg.ordinal()]));
            damage(data, leg, step);
            remaining -= step;
        }
        if (remaining > 0.001f) {
            damageBody(player, remaining, source);
        }
    }

    private static void damageThermal(ServerPlayer player, BodyHealthData data, float amount, DamageSource source) {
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
        float body = 0f;
        while (remaining > 0.001f) {
            BodyHealth.Part part = unprotected.get(player.getRandom().nextInt(unprotected.size()));
            float step = Math.min(1f, remaining);
            if (part == TORSO) {
                body += step;
            } else {
                damage(data, part, step);
            }
            remaining -= step;
        }
        if (body > 0f) {
            damageBody(player, body, source);
        }
    }

    private static void damageBody(ServerPlayer player, float amount, DamageSource source) {
        float health = player.getHealth() - amount;
        if (health <= 0f) {
            player.setHealth(0f);
            player.die(source);
        } else {
            player.setHealth(health);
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
