package io.github.ChanesCMD.trailcraft.projectile;

import io.github.ChanesCMD.trailcraft.init.ModItems;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;

/** Брошенный камешек: лёгкий снаряд с уроном от силы замаха. */
public class PebbleProjectile extends ThrowableItemProjectile {
    private float damage = 1.0f;

    public PebbleProjectile(EntityType<? extends PebbleProjectile> type, Level level) {
        super(type, level);
    }

    public void setDamage(float damage) {
        this.damage = damage;
    }

    @Override
    protected Item getDefaultItem() {
        return ModItems.ANDESITE_PEBBLE.get();
    }

    @Override
    protected void onHitEntity(EntityHitResult result) {
        super.onHitEntity(result);
        Entity target = result.getEntity();
        if (target instanceof LivingEntity living) {
            living.hurt(damageSources().thrown(this, getOwner()), damage);
        }
    }

    @Override
    public void handleEntityEvent(byte id) {
        if (id == 3) {
            for (int i = 0; i < 6; i++) {
                level().addParticle(new net.minecraft.core.particles.ItemParticleOption(
                                net.minecraft.core.particles.ParticleTypes.ITEM, getItem()),
                        getX(), getY(), getZ(),
                        (random.nextDouble() - 0.5) * 0.2,
                        random.nextDouble() * 0.2,
                        (random.nextDouble() - 0.5) * 0.2);
            }
        } else {
            super.handleEntityEvent(id);
        }
    }

    @Override
    public void setItem(ItemStack stack) {
        super.setItem(stack.copy());
    }
}
