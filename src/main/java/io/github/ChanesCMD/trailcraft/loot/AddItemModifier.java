package io.github.ChanesCMD.trailcraft.loot;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.github.ChanesCMD.trailcraft.TrailCraft;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.neoforged.neoforge.common.loot.IGlobalLootModifier;
import net.neoforged.neoforge.common.loot.LootModifier;

/**
 * Добавляет предмет в лут моба (например, мелкую сырую шкуру лисе или фенеку).
 * Условия задаются в JSON, обычно entity_properties по типу сущности.
 */
public class AddItemModifier extends LootModifier {
    public static final MapCodec<AddItemModifier> CODEC = RecordCodecBuilder.mapCodec(instance -> codecStart(instance)
            .and(BuiltInRegistries.ITEM.byNameCodec().fieldOf("item").forGetter(m -> m.item))
            .and(Codec.INT.optionalFieldOf("min", 1).forGetter(m -> m.min))
            .and(Codec.INT.optionalFieldOf("max", 1).forGetter(m -> m.max))
            .apply(instance, AddItemModifier::new));

    public static MapCodec<AddItemModifier> serializer() {
        return CODEC;
    }

    private final Item item;
    private final int min;
    private final int max;

    public AddItemModifier(LootItemCondition[] conditions, Item item, int min, int max) {
        super(conditions);
        this.item = item;
        this.min = Math.max(1, Math.min(min, max));
        this.max = Math.max(this.min, max);
    }

    @Override
    protected ObjectArrayList<ItemStack> doApply(ObjectArrayList<ItemStack> loot, LootContext context) {
        int count = min + context.getRandom().nextInt(max - min + 1);
        loot.add(new ItemStack(item, count));
        return loot;
    }

    @Override
    public MapCodec<? extends IGlobalLootModifier> codec() {
        return CODEC;
    }
}
