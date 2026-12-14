package io.github.ChanesCMD.trailcraft.animal;

import io.github.ChanesCMD.trailcraft.TrailCraft;
import io.github.ChanesCMD.trailcraft.init.ModItems;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.animal.Sheep;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.storage.loot.LootTable;

/**
 * Овца: свой тип и модель, ванильное поведение (размножение, цвет шерсти), но своя стрижка — 1–3 шерсти
 * (TrailSheep.shear), а не ванильные блоки. Ванильная овца отращивает шерсть, только съев ванильную траву; здесь
 * шерсть ещё и сама отрастает, пока овца стоит на земле (почвы — в #minecraft:dirt).
 */
public class TrailSheep extends Sheep {
    /** Шерсть отрастает на земле в среднем за столько тиков (5 минут). */
    private static final int REGROW_TICKS = 6000;
    /** Лут уже постриженной овцы: шерстяной шкуры нет, падает обычная сырая (scripts/gen_animals.py). */
    private static final ResourceKey<LootTable> SHEARED_LOOT = ResourceKey.create(Registries.LOOT_TABLE,
            ResourceLocation.fromNamespaceAndPath(TrailCraft.MODID, "entities/sheep_sheared"));

    public TrailSheep(EntityType<? extends Sheep> type, Level level) {
        super(type, level);
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (!level().isClientSide && isSheared() && random.nextInt(REGROW_TICKS) == 0
                && level().getBlockState(blockPosition().below()).is(BlockTags.DIRT)) {
            ate();
        }
    }

    @Override
    public boolean isFood(ItemStack stack) {
        return super.isFood(stack) || stack.is(Species.of(getType()).food);
    }

    /** Стрижка даёт свою шерсть (1–3), а не ванильные блоки: блок собирается из 4 шерсти, шерсть — сырьё для войлока и одежды. */
    @Override
    public void shear(SoundSource source) {
        level().playSound(null, this, SoundEvents.SHEEP_SHEAR, source, 1.0f, 1.0f);
        setSheared(true);
        spawnAtLocation(new ItemStack(ModItems.WOOL.get(), 1 + random.nextInt(3)));
    }

    /** Кремнёвые ножницы свои: ванильная овца признаёт только Items.SHEARS, поэтому повторяем её проверку для них. */
    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!stack.is(ModItems.FLINT_SHEARS.get())) {
            return super.mobInteract(player, hand);
        }
        if (!level().isClientSide && readyForShearing()) {
            shear(SoundSource.PLAYERS);
            gameEvent(GameEvent.SHEAR, player);
            EquipmentSlot slot = hand == InteractionHand.MAIN_HAND ? EquipmentSlot.MAINHAND : EquipmentSlot.OFFHAND;
            stack.hurtAndBreak(1, player, slot);
            return InteractionResult.SUCCESS;
        }
        return InteractionResult.CONSUME;
    }

    @Override
    public Sheep getBreedOffspring(ServerLevel level, AgeableMob partner) {
        Sheep child = Breeding.child(this, level);
        if (child != null && partner instanceof Sheep other) {
            child.setColor(random.nextBoolean() ? getColor() : other.getColor());
        }
        return child;
    }

    /** Остриженная овца не роняет шерстяную шкуру — шерсть с неё уже сняли. */
    @Override
    public ResourceKey<LootTable> getDefaultLootTable() {
        return isSheared() ? SHEARED_LOOT : super.getDefaultLootTable();
    }
}
