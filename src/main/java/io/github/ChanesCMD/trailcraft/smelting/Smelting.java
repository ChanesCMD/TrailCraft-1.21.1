package io.github.ChanesCMD.trailcraft.smelting;

import com.mojang.serialization.Codec;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

/**
 * Плавка в кувшине (как в TerraFirmaCraft). Каждый предмет в кувшине — одна единица металла (один слиток, UNIT mB):
 * в кувшин кладут только шихту — чистую (кусок руды или 3 самородка, раздробленные молотком) или сплавную (её
 * смешивают из чистой без молотка). Шихта сплавов раскладывается на чистые металлы по своему составу. Потом весь
 * кувшин плавится разом в жидкий металл (Molten): один металл — он сам; доли металлов попали в состав сплава — сплав
 * (так сплав можно собрать прямо в кувшине из шихты: 3 меди и 1 олово — 4 единицы бронзы); иначе металлы не
 * сплавляются и печь кувшин не плавит. Жидкий металл разливают по формам (Mold). Железо, никель, литий и алюминий
 * в малой сыродутной печи не плавятся — шихты для них нет.
 */
public final class Smelting {
    /** Жидкого металла на один слиток (одну форму), mB. */
    public static final int UNIT = 100;
    /** Верхняя граница нагрева кувшина, °C. */
    public static final int MAX_TEMPERATURE = 1200;

    /** Чистые металлы (то, на что раскладывается всё в кувшине) и сплавы. Слиток — id предмета. */
    public enum Metal {
        COPPER("minecraft:copper_ingot", 0xE88454, 1085), TIN("trailcraft:tin_ingot", 0xD2D6DA, 232),
        ZINC("create:zinc_ingot", 0xB0BEBE, 420), BISMUTH("trailcraft:bismuth_ingot", 0xC8AABE, 271),
        LEAD("trailcraft:lead_ingot", 0x828AA0, 327), GOLD("minecraft:gold_ingot", 0xF8CC4A, 1064),
        TIN_BRONZE("trailcraft:tin_bronze_ingot", 0xD6A050, 950),
        BISMUTH_BRONZE("trailcraft:bismuth_bronze_ingot", 0xBE9664, 950),
        BRASS("create:brass_ingot", 0xE2BE52, 900);

        public static final Codec<Metal> CODEC = Codec.STRING.xmap(id -> valueOf(id.toUpperCase(Locale.ROOT)), Metal::id);
        public static final StreamCodec<ByteBuf, Metal> STREAM_CODEC =
                ByteBufCodecs.VAR_INT.map(i -> values()[i], Metal::ordinal);

        private final ResourceLocation ingot;
        /** Цвет застывшего металла в залитой форме (как METAL_COLORS в scripts/gen_casting.py). */
        public final int color;
        /** Реальная температура плавления, °C. */
        public final int meltingPoint;

        Metal(String ingot, int color, int meltingPoint) {
            this.ingot = ResourceLocation.parse(ingot);
            this.color = color;
            this.meltingPoint = meltingPoint;
        }

        public int meltingPoint() {
            return meltingPoint;
        }

        public Item ingot() {
            return BuiltInRegistries.ITEM.get(ingot);
        }

        public String id() {
            return name().toLowerCase(Locale.ROOT);
        }

        /** «медь», «оловянная бронза». */
        public String nameKey() {
            return "metal.trailcraft." + id();
        }

        /** «Жидкая медь». */
        public String moltenKey() {
            return "metal.trailcraft." + id() + ".molten";
        }

        /** Материал инструментов из этого металла (головки в формах) или null: инструментов из него нет. */
        public String toolMaterial() {
            return switch (this) {
                case COPPER -> "copper";
                case TIN_BRONZE, BISMUTH_BRONZE -> "bronze";
                default -> null;
            };
        }
    }

    /** Сплав: доля каждого металла от … до … (больше ничего в кувшине быть не должно). */
    private record Alloy(Metal result, Map<Metal, double[]> parts) {}

    private static final List<Alloy> ALLOYS = List.of(
            new Alloy(Metal.TIN_BRONZE, Map.of(Metal.COPPER, new double[]{0.70, 0.80}, Metal.TIN, new double[]{0.20, 0.30})),
            new Alloy(Metal.BRASS, Map.of(Metal.COPPER, new double[]{0.70, 0.80}, Metal.ZINC, new double[]{0.20, 0.30})),
            new Alloy(Metal.BISMUTH_BRONZE, Map.of(Metal.COPPER, new double[]{0.45, 0.55},
                    Metal.BISMUTH, new double[]{0.20, 0.30}, Metal.ZINC, new double[]{0.20, 0.30})));

    /** Состав одной единицы предмета: металл → доля. */
    private static final Map<ResourceLocation, Map<Metal, Double>> MELTS = new HashMap<>();

    static {
        // В кувшине плавится только шихта: её дробят из кусков руды молотком (или 3 самородка + каменный молоток)
        pure("trailcraft:copper_mix", Metal.COPPER);
        pure("trailcraft:tin_mix", Metal.TIN);
        pure("trailcraft:zinc_mix", Metal.ZINC);
        pure("trailcraft:bismuth_mix", Metal.BISMUTH);
        pure("trailcraft:lead_mix", Metal.LEAD);
        pure("trailcraft:gold_mix", Metal.GOLD);
        MELTS.put(ResourceLocation.parse("trailcraft:tin_bronze_mix"),
                Map.of(Metal.COPPER, 0.75, Metal.TIN, 0.25));
        MELTS.put(ResourceLocation.parse("trailcraft:brass_mix"),
                Map.of(Metal.COPPER, 0.75, Metal.ZINC, 0.25));
        MELTS.put(ResourceLocation.parse("trailcraft:bismuth_bronze_mix"),
                Map.of(Metal.COPPER, 0.5, Metal.BISMUTH, 0.25, Metal.ZINC, 0.25));
    }

    private static void pure(String id, Metal metal) {
        MELTS.put(ResourceLocation.parse(id), Map.of(metal, 1.0));
    }

    /** Предметы, которые плавятся в чистый металл metal (для JEI). */
    public static List<Item> sources(Metal metal) {
        List<Item> items = new ArrayList<>();
        MELTS.forEach((id, parts) -> {
            if (parts.size() == 1 && parts.containsKey(metal)) {
                Item item = BuiltInRegistries.ITEM.get(id);
                if (item != Items.AIR) {
                    items.add(item);
                }
            }
        });
        items.sort(java.util.Comparator.comparing(i -> BuiltInRegistries.ITEM.getKey(i).toString()));
        return items;
    }

    /** Все предметы, которые кладутся в кувшин (для JEI). */
    public static List<Item> meltables() {
        List<Item> items = new ArrayList<>();
        for (ResourceLocation id : MELTS.keySet()) {
            Item item = BuiltInRegistries.ITEM.get(id);
            if (item != Items.AIR) {
                items.add(item);
            }
        }
        items.sort(java.util.Comparator.comparing(i -> BuiltInRegistries.ITEM.getKey(i).toString()));
        return items;
    }

    /** Плавится ли предмет в малой сыродутной печи (можно ли положить его в кувшин). */
    public static boolean melts(ItemStack stack) {
        return !stack.isEmpty() && MELTS.containsKey(BuiltInRegistries.ITEM.getKey(stack.getItem()));
    }

    /** Сколько тиков плавить столько единиц. */
    public static int time(int units) {
        return 200 + 40 * units;
    }

    /** Есть ли в содержимом кувшина то, что не плавится (мелочь): такой кувшин печь не плавит. */
    public static boolean hasForeign(List<ItemStack> contents) {
        return contents.stream().anyMatch(stack -> !stack.isEmpty() && !melts(stack));
    }

    /** Во что расплавится содержимое кувшина при достаточно высокой температуре. */
    public static Optional<Molten> melt(List<ItemStack> contents) {
        return melt(contents, MAX_TEMPERATURE);
    }

    /**
     * Плавит содержимое, только если кувшин нагрет до температуры плавления итогового металла/сплава.
     * Температуры — реальные (см. {@link Metal#meltingPoint()}).
     */
    public static Optional<Molten> melt(List<ItemStack> contents, int temperature) {
        if (hasForeign(contents)) {
            return Optional.empty();
        }
        Map<Metal, Double> amounts = new EnumMap<>(Metal.class);
        int total = 0;
        for (ItemStack stack : contents) {
            if (!melts(stack)) {
                continue;
            }
            total += stack.getCount();
            MELTS.get(BuiltInRegistries.ITEM.getKey(stack.getItem()))
                    .forEach((metal, share) -> amounts.merge(metal, share * stack.getCount(), Double::sum));
        }
        if (total == 0) {
            return Optional.empty();
        }
        Metal single = null;
        for (Map.Entry<Metal, Double> e : amounts.entrySet()) {
            if (e.getValue() / total > 0.999) {
                single = e.getKey();
            }
        }
        if (single == null) {
            single = alloy(amounts, total);
        }
        if (single == null || temperature < single.meltingPoint()) {
            return Optional.empty();
        }
        return Optional.of(new Molten(single, total * UNIT));
    }

    /** До какой температуры нужно греть кувшин для этого содержимого; 0 — плавить нечего. */
    public static int requiredTemperature(List<ItemStack> contents) {
        return melt(contents, MAX_TEMPERATURE).map(m -> m.metal().meltingPoint()).orElse(0);
    }

    private static Metal alloy(Map<Metal, Double> amounts, int total) {
        for (Alloy alloy : ALLOYS) {
            if (!alloy.parts().keySet().containsAll(amounts.keySet())) {
                continue;
            }
            boolean fits = true;
            for (Map.Entry<Metal, double[]> part : alloy.parts().entrySet()) {
                double share = amounts.getOrDefault(part.getKey(), 0.0) / total;
                if (share < part.getValue()[0] - 1.0E-6 || share > part.getValue()[1] + 1.0E-6) {
                    fits = false;
                    break;
                }
            }
            if (fits) {
                return alloy.result();
            }
        }
        return null;
    }

    private Smelting() {}
}
