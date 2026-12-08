package io.github.ChanesCMD.trailcraft.food;

import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

import java.util.Locale;

/** Сроки годности по типам еды. Всё, что не распознано, живёт 7 дней. */
public final class FoodShelfLife {
    public static final int DEFAULT_DAYS = 7;
    public static final int INFINITE_DAYS = 9999;

    public static int day(Level level) {
        return (int) (level.getDayTime() / 24000L);
    }

    public static boolean isFood(ItemStack stack) {
        return !stack.isEmpty() && stack.has(DataComponents.FOOD);
    }

    public static FoodAge fresh(ItemStack stack, int day) {
        int shelf = days(stack);
        return new FoodAge(day, day + shelf, day + shelf + Math.max(1, shelf / 2), 0);
    }

    public static void ensure(ItemStack stack, Level level) {
        if (level.isClientSide) {
            return;
        }
        if (isFood(stack) && !stack.has(io.github.ChanesCMD.trailcraft.init.ModComponents.FOOD_AGE.get())) {
            stack.set(io.github.ChanesCMD.trailcraft.init.ModComponents.FOOD_AGE.get(),
                    fresh(stack, day(level)));
        }
    }

    public static int days(ItemStack stack) {
        ResourceLocation id = BuiltInRegistries.ITEM.getKey(stack.getItem());
        String path = id.getPath().toLowerCase(Locale.ROOT);
        if (path.contains("honey_bottle") || path.contains("golden_apple")) return INFINITE_DAYS;
        if (path.startsWith("cooked_") || path.contains("baked") || path.contains("smoked")) return 8;
        if (path.contains("bread") || path.contains("cookie") || path.contains("pie") || path.contains("cake")) return 7;
        if (path.contains("stew") || path.contains("soup")) return 3;
        if (path.contains("beef") || path.contains("porkchop") || path.contains("chicken")
                || path.contains("mutton") || path.contains("rabbit") || path.contains("cod")
                || path.contains("salmon") || path.contains("fish")) return 3;
        if (path.contains("cheese")) return 25;
        if (path.contains("berry") || path.contains("berries")) return 4;
        if (path.contains("apple") || path.contains("pear") || path.contains("plum")
                || path.contains("cherry") || path.contains("apricot") || path.contains("fruit")) return 6;
        if (path.contains("potato") || path.contains("carrot") || path.contains("beetroot")
                || path.contains("cabbage") || path.contains("onion") || path.contains("turnip")
                || path.contains("vegetable") || path.contains("crop")) return 10;
        if (path.contains("egg") || path.contains("milk")) return 5;
        return DEFAULT_DAYS;
    }

    private FoodShelfLife() {}
}
