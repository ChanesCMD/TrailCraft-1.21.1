package io.github.ChanesCMD.trailcraft.health;

import io.github.ChanesCMD.trailcraft.TrailCraft;
import io.github.ChanesCMD.trailcraft.climate.ClimateEvents;
import io.github.ChanesCMD.trailcraft.init.ModParticles;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.protocol.game.ClientboundHurtAnimationPacket;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingEvent;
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
    private static final ResourceKey<DamageType> BLEEDING = ResourceKey.create(Registries.DAMAGE_TYPE,
            ResourceLocation.fromNamespaceAndPath(TrailCraft.MODID, "bleeding"));
    public static final ResourceKey<DamageType> CLIMATE_HEAT = ResourceKey.create(Registries.DAMAGE_TYPE,
            ResourceLocation.fromNamespaceAndPath(TrailCraft.MODID, "climate_heat"));

    @SubscribeEvent
    public static void onDamage(LivingIncomingDamageEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }
        float amount = event.getAmount();
        if (amount <= 0f) {
            return;
        }
        DamageSource source = event.getSource();
        BodyHealthData data = BodyHealth.data(player);
        data.lastCause = source;
        DamageResult result;
        if (source.is(DamageTypes.FALL)) {
            result = damageFall(player, data, amount);
        } else if (source.is(DamageTypes.FREEZE)) {
            result = damageClimate(player, data, amount, false);
        } else if (source.is(CLIMATE_HEAT)) {
            result = damageClimate(player, data, amount, true);
        } else if (source.is(DamageTypeTags.IS_FIRE)) {
            result = damageThermal(player, data, amount);
        } else {
            result = new DamageResult(amount, false);
        }
        if (result.body() > 0f) {
            // Ванильный урон телу: остаются звук и покачивание камеры.
            event.setAmount(result.body());
        } else {
            event.setCanceled(true);
            if (result.part()) {
                hurtEffect(player);
            }
        }
        BodySync.send(player);
    }

    @SubscribeEvent
    public static void onHeal(LivingHealEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }
        BodyHealthData data = BodyHealth.data(player);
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

    /**
     * Сломанная нога подводит: прыжок выходит только с шансом 50 % (одна нога) или 25 % (две),
     * иначе игрок лишь беспомощно подскакивает на 0,25 блока. Проверяем на клиенте — прыжок
     * игрока считается там, и погашенная скорость не даст серверу увидеть прыжок.
     */
    @SubscribeEvent
    public static void onJump(LivingEvent.LivingJumpEvent event) {
        if (!(event.getEntity() instanceof Player player) || !player.level().isClientSide
                || !player.isLocalPlayer()) {
            return;
        }
        int broken = 0;
        if (BodyHealth.isDestroyed(player, LEFT_LEG)) {
            broken++;
        }
        if (BodyHealth.isDestroyed(player, RIGHT_LEG)) {
            broken++;
        }
        if (broken == 0) {
            return;
        }
        float chance = broken >= 2 ? BodyHealth.JUMP_CHANCE_BOTH_LEGS : BodyHealth.JUMP_CHANCE_ONE_LEG;
        if (player.getRandom().nextFloat() < chance) {
            return;
        }
        Vec3 movement = player.getDeltaMovement();
        player.setDeltaMovement(movement.x, BodyHealth.FAILED_JUMP_POWER, movement.z);
        player.playSound(SoundEvents.PLAYER_SMALL_FALL, 0.35f, 0.7f);
    }

    @SubscribeEvent
    public static void onTick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || player.level().isClientSide) {
            return;
        }
        if (player.isDeadOrDying()) {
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

        // После КД часть встаёт с 1 HP и дальше лечится постепенно, по 1 HP раз в 2 секунды,
        // пока тело сыто и здоровье тела полное. Лечение тратит насыщение, как обычная регенерация.
        int healedParts = 0;
        if (player.getHealth() >= player.getMaxHealth() && player.tickCount % 40 == 0
                && player.getFoodData().getSaturationLevel() > 0f) {
            for (BodyHealth.Part part : new BodyHealth.Part[]{HEAD, LEFT_ARM, RIGHT_ARM, LEFT_LEG, RIGHT_LEG}) {
                int i = part.ordinal();
                if (data.cooldown[i] == 0 && data.hp[i] < BodyHealth.MAX[i]) {
                    data.hp[i] = Math.min(BodyHealth.MAX[i], data.hp[i] + 1f);
                    healedParts++;
                }
            }
        }
        if (healedParts > 0) {
            player.causeFoodExhaustion(6f * healedParts);
            BodySync.send(player);
        }

        // Счётчик урона от крови идёт всегда; пауза бинта только отодвигает следующий удар.
        if (data.bleedTimer > 0) {
            data.bleedTimer--;
        }

        // Джутовый бинт: временно останавливает кровотечение выбранной конечности.
        // Если конечность успела вылечиться, бинт снимается сразу — и на сервере, и на худе.
        boolean bleedChanged = false;
        for (int i = 0; i < data.bleedPause.length; i++) {
            if (data.bleedPause[i] <= 0) {
                continue;
            }
            if (data.hp[i] > 0f) {
                data.bleedPause[i] = 0;
                bleedChanged = true;
                continue;
            }
            data.bleedPause[i]--;
            if (data.bleedPause[i] == 0) {
                // Бинт истёк: кровь снова идёт (капли сразу), но HP она отнимает только через 1 с.
                data.bleedTimer = Math.max(data.bleedTimer, BodyHealth.BLEED_RESUME_DELAY);
                player.level().playSound(null, player.getX(), player.getY(), player.getZ(),
                        SoundEvents.ARMOR_EQUIP_LEATHER, SoundSource.PLAYERS, 0.4f, 0.5f);
                bleedChanged = true;
            }
        }
        if (bleedChanged) {
            BodySync.send(player);
        }

        // Тело теряет HP от уничтоженных частей: голова — 10 за тик, конечности вместе — 2 HP за 2 секунды.
        // В креативе кровь не отнимает здоровье (и не капает): иначе можно умереть на ровном месте.
        boolean creative = player.isCreative();
        float before = player.getHealth();
        float health = before;
        if (!creative && data.hp[HEAD.ordinal()] <= 0f) {
            health -= 10f;
        }
        if (!creative && data.bleedTimer == 0) {
            for (BodyHealth.Part part : new BodyHealth.Part[]{LEFT_ARM, RIGHT_ARM, LEFT_LEG, RIGHT_LEG}) {
                if (data.hp[part.ordinal()] <= 0f && data.bleedPause[part.ordinal()] <= 0) {
                    health -= 2f;
                    data.bleedTimer = BodyHealth.BLEED_PERIOD;
                    break;
                }
            }
        }
        if (health < before) {
            data.bleedDamage += before - Math.max(0f, health);
        }
        if (health < player.getHealth() && player.tickCount % 10 == 0) {
            player.level().playSound(null, player.getX(), player.getY(), player.getZ(),
                    SoundEvents.PLAYER_HURT, SoundSource.PLAYERS, 0.35f, 1f);
        }
        if (health <= 0f) {
            // Причиной становится последний удар, а не кровотечение, если удар был не от крови.
            DamageSource deathCause;
            if (data.lastCause != null) {
                deathCause = data.lastCause;
            } else if (data.bleedDamage >= 3f) {
                deathCause = player.damageSources().source(BLEEDING);
            } else {
                deathCause = player.damageSources().generic();
            }
            player.getCombatTracker().recordDamage(deathCause, before);
            player.setHealth(0f);
            player.die(deathCause);
            return;
        }
        if (health < player.getHealth()) {
            player.setHealth(health);
        }

        // Кровь: мелкие капли густо падают вокруг игрока, пока какая-то часть кровоточит.
        boolean bleeding = data.hp[HEAD.ordinal()] <= 0f;
        for (BodyHealth.Part part : new BodyHealth.Part[]{LEFT_ARM, RIGHT_ARM, LEFT_LEG, RIGHT_LEG}) {
            if (data.hp[part.ordinal()] <= 0f && data.bleedPause[part.ordinal()] <= 0) {
                bleeding = true;
            }
        }
        if (bleeding && !creative && player.tickCount % 2 == 0) {
            ServerLevel level = player.serverLevel();
            for (int i = 0; i < 1; i++) {
                double px = player.getX() + (player.getRandom().nextDouble() - 0.5) * 0.8;
                double py = player.getY() + 0.4 + player.getRandom().nextDouble() * 1.0;
                double pz = player.getZ() + (player.getRandom().nextDouble() - 0.5) * 0.8;
                level.sendParticles(ModParticles.BLOOD_DROP.get(), px, py, pz, 1, 0.0, -0.08, 0.0, 0.01);
            }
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

    private static DamageResult damageFall(ServerPlayer player, BodyHealthData data, float amount) {
        float remaining = amount;
        boolean part = false;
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
            part = true;
            remaining -= step;
        }
        return new DamageResult(remaining, part);
    }

    private static DamageResult damageThermal(ServerPlayer player, BodyHealthData data, float amount) {
        List<BodyHealth.Part> unprotected = new ArrayList<>();
        if (player.getItemBySlot(EquipmentSlot.HEAD).isEmpty()) {
            unprotected.add(HEAD);
        }
        boolean chest = !player.getItemBySlot(EquipmentSlot.CHEST).isEmpty();
        boolean torsoAllowed = !chest;
        if (!chest) {
            unprotected.add(LEFT_ARM);
            unprotected.add(RIGHT_ARM);
        }
        boolean legs = !player.getItemBySlot(EquipmentSlot.LEGS).isEmpty()
                || !player.getItemBySlot(EquipmentSlot.FEET).isEmpty();
        if (!legs) {
            unprotected.add(LEFT_LEG);
            unprotected.add(RIGHT_LEG);
        }

        // Тело получает тепловой удар только когда уже хотя бы две конечности ниже половины HP.
        int lowLimbs = lowLimbs(data);

        List<BodyHealth.Part> pool = new ArrayList<>();
        for (BodyHealth.Part part : unprotected) {
            if (part != TORSO && data.hp[part.ordinal()] > 0f) {
                pool.add(part);
            }
        }
        if (torsoAllowed && lowLimbs >= 2) {
            pool.add(TORSO);
        }
        if (pool.isEmpty()) {
            return new DamageResult(0f, false);
        }

        // Тепло/холод бьёт сразу по 2–3 частям, каждая получает полный урон удара.
        int count = Math.min(pool.size(), 2 + player.getRandom().nextInt(2));
        float body = 0f;
        boolean partDamaged = false;
        for (int i = 0; i < count; i++) {
            BodyHealth.Part part = pool.remove(player.getRandom().nextInt(pool.size()));
            if (part == TORSO) {
                body += amount;
            } else {
                damage(data, part, amount);
                partDamaged = true;
            }
        }
        return new DamageResult(body, partDamaged);
    }

    /**
     * Холод/жара по температурным зонам. Горячие/холодные зоны бьют по своим частям тела:
     * голова → голова, торс с руками → обе руки + торс, ноги/ступни → обе ноги.
     * При холоде торс получает урон только после конечностей; при жаре — сразу.
     * Ванильная броня здесь не участвует: зоны уже учитывают нашу одежду.
     */
    private static DamageResult damageClimate(ServerPlayer player, BodyHealthData data, float amount, boolean heat) {
        float[] temperatures = ClimateEvents.localTemperatures(player, true);
        boolean head = affected(temperatures[0], heat);
        boolean torsoArms = affected(temperatures[1], heat);
        boolean legs = affected(temperatures[2], heat) || affected(temperatures[3], heat);
        boolean torsoAllowed = torsoArms && (heat || lowLimbs(data) >= 1);
        float body = 0f;
        boolean partDamaged = false;
        if (head) {
            partDamaged |= damagePart(data, HEAD, amount);
        }
        if (torsoArms) {
            partDamaged |= damagePart(data, LEFT_ARM, amount);
            partDamaged |= damagePart(data, RIGHT_ARM, amount);
        }
        if (torsoAllowed) {
            body += amount;
        }
        if (legs) {
            partDamaged |= damagePart(data, LEFT_LEG, amount);
            partDamaged |= damagePart(data, RIGHT_LEG, amount);
        }
        return new DamageResult(body, partDamaged);
    }

    private static boolean affected(float temperature, boolean heat) {
        return heat ? temperature > ClimateEvents.HEAT_LIMIT : temperature < ClimateEvents.COLD_LIMIT;
    }

    private static boolean damagePart(BodyHealthData data, BodyHealth.Part part, float amount) {
        if (part == TORSO || data.hp[part.ordinal()] <= 0f) {
            return false;
        }
        damage(data, part, amount);
        return true;
    }

    private static int lowLimbs(BodyHealthData data) {
        int low = 0;
        for (BodyHealth.Part limb : new BodyHealth.Part[]{LEFT_ARM, RIGHT_ARM, LEFT_LEG, RIGHT_LEG}) {
            if (data.hp[limb.ordinal()] < BodyHealth.MAX[limb.ordinal()] / 2f) {
                low++;
            }
        }
        return low;
    }

    /** Раскалённая земля бьёт по одной ноге за раз; любая обувь проверяется в ClimateEvents. */
    public static void damageHotGround(ServerPlayer player, float amount) {
        BodyHealthData data = BodyHealth.data(player);
        BodyHealth.Part leg = player.getRandom().nextBoolean() ? LEFT_LEG : RIGHT_LEG;
        if (data.hp[leg.ordinal()] <= 0f) {
            leg = leg == LEFT_LEG ? RIGHT_LEG : LEFT_LEG;
        }
        if (data.hp[leg.ordinal()] <= 0f) {
            return;
        }
        damage(data, leg, amount);
        BodySync.send(player);
        hurtEffect(player);
    }

    /** Звук удара и покачивание камеры, когда тело не получило урона, а часть тела — да. */
    private static void hurtEffect(ServerPlayer player) {
        player.level().playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.PLAYER_HURT, SoundSource.PLAYERS, 0.6f, 1f);
        player.animateHurt(player.getYRot());
        player.connection.send(new ClientboundHurtAnimationPacket(player));
    }

    private record DamageResult(float body, boolean part) {}

    /** Наносит урон части и, если она только что уничтожена, запускает 90-секундный КД. */
    private static void damage(BodyHealthData data, BodyHealth.Part part, float amount) {
        int i = part.ordinal();
        if (data.hp[i] <= 0f) {
            return;
        }
        data.hp[i] = Math.max(0f, data.hp[i] - amount);
        if (data.hp[i] <= 0f) {
            data.cooldown[i] = BodyHealth.DESTROY_COOLDOWN;
            // Кровь только что пошла: первый урон — не раньше обычного интервала.
            data.bleedTimer = Math.max(data.bleedTimer, BodyHealth.BLEED_PERIOD);
        }
    }

    private BodyHealthEvents() {}
}
