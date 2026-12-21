package io.github.ChanesCMD.trailcraft.smelting;

import io.github.ChanesCMD.trailcraft.init.ModComponents;
import io.github.ChanesCMD.trailcraft.TrailCraft;
import net.minecraft.ChatFormatting;
import net.minecraft.core.NonNullList;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.level.Level;

import java.util.List;
import java.util.Optional;

/**
 * Кувшин (как малый сосуд в TerraFirmaCraft): ПКМ в правой руке — окно на 4 слота, туда кладут куски руды, шихту и
 * слитки (Smelting.melts, по 16) и мелочь — палки, солому, кирпичи, комки глины… (тэг JUG_ITEMS, по 64).
 * В малой сыродутной печи кувшин нагревается (компонент trailcraft:heat, 0..MAX_HEAT): с MELT_HEAT металл в нём
 * становится жидким (Molten, компонент trailcraft:molten) и его можно разлить по формам, пока кувшин не остыл.
 * На воле кувшин остывает сам; содержимое — в компоненте trailcraft:contents.
 */
public class JugItem extends Item {
    public static final int SLOTS = 4, SLOT_LIMIT = 16, SMALL_LIMIT = 64;
    /** Нагрев: 0..MAX_HEAT °C; печь греет на 1 °C за HEAT_EVERY тиков, остывание — на COOL_AMOUNT °C за COOL_EVERY. */
    public static final int MAX_HEAT = Smelting.MAX_TEMPERATURE;
    public static final int HEAT_EVERY = 1, COOL_EVERY = 20, COOL_AMOUNT = 3;
    /** Выше этой температуры формы и заготовки считаются горячими: их держат только щипцами. */
    public static final int HOT_TEMPERATURE = 40;
    /** Выше этой температуры всё неметаллическое в кувшине сгорает. */
    public static final int BURN_TEMPERATURE = 150;
    public static final TagKey<Item> JUG_ITEMS = TagKey.create(Registries.ITEM,
            ResourceLocation.fromNamespaceAndPath(TrailCraft.MODID, "jug_items"));

    public JugItem(Properties properties) {
        super(properties);
    }

    /** Можно ли положить предмет в кувшин. */
    public static boolean fits(ItemStack stack) {
        return Smelting.melts(stack) || stack.is(JUG_ITEMS);
    }

    /** Сколько таких предметов влезает в слот кувшина. */
    public static int limit(ItemStack stack) {
        return Smelting.melts(stack) ? SLOT_LIMIT : SMALL_LIMIT;
    }

    /** Содержимое кувшина (всегда SLOTS стаков, пустые — EMPTY). */
    public static NonNullList<ItemStack> contents(ItemStack jug) {
        NonNullList<ItemStack> items = NonNullList.withSize(SLOTS, ItemStack.EMPTY);
        ItemContainerContents contents = jug.get(ModComponents.CONTENTS.get());
        if (contents != null) {
            contents.copyInto(items);
        }
        return items;
    }

    public static void clear(ItemStack jug) {
        jug.remove(ModComponents.CONTENTS.get());
    }

    /** Есть ли в кувшине металл (то, что вообще плавится). */
    public static boolean hasMetal(ItemStack jug) {
        return contents(jug).stream().anyMatch(stack -> !stack.isEmpty() && Smelting.melts(stack));
    }

    /** Есть ли в кувшине что-то неметаллическое (палки, солома, еда, мусор). */
    public static boolean hasNonMetal(ItemStack jug) {
        return contents(jug).stream().anyMatch(stack -> !stack.isEmpty() && !Smelting.melts(stack));
    }

    public static boolean hasMixedContents(ItemStack jug) {
        return hasMetal(jug) && hasNonMetal(jug);
    }

    /**
     * Сжигает всё неметаллическое содержимое. Возвращает true, если что-то сгорело.
     * Нужно вызывать на сервере, когда нагрев выше {@link #BURN_TEMPERATURE}.
     */
    public static boolean burnNonMetals(ItemStack jug) {
        NonNullList<ItemStack> items = contents(jug);
        boolean changed = false;
        for (int i = 0; i < items.size(); i++) {
            ItemStack stack = items.get(i);
            if (!stack.isEmpty() && !Smelting.melts(stack)) {
                items.set(i, ItemStack.EMPTY);
                changed = true;
            }
        }
        if (changed) {
            if (items.stream().allMatch(ItemStack::isEmpty)) {
                clear(jug);
            } else {
                jug.set(ModComponents.CONTENTS.get(), ItemContainerContents.fromItems(items));
            }
        }
        return changed;
    }

    /** Жидкий металл в кувшине или null. */
    public static Molten molten(ItemStack jug) {
        return jug.get(ModComponents.MOLTEN.get());
    }

    /** Записывает остаток жидкого металла (0 — кувшин пуст). */
    public static void setMolten(ItemStack jug, Molten molten) {
        if (molten == null || molten.amount() <= 0) {
            jug.remove(ModComponents.MOLTEN.get());
        } else {
            jug.set(ModComponents.MOLTEN.get(), molten);
        }
    }

    /** Нагрев предмета (кувшина, формы или заготовки) в °C, 0 — холодный. */
    public static int heat(ItemStack jug) {
        Integer heat = jug.get(ModComponents.HEAT.get());
        return heat == null ? 0 : heat;
    }

    public static void setHeat(ItemStack jug, int heat) {
        heat = Mth.clamp(heat, 0, MAX_HEAT);
        if (heat <= 0) {
            jug.remove(ModComponents.HEAT.get());
        } else {
            jug.set(ModComponents.HEAT.get(), heat);
        }
    }

    /** Остужает предмет на COOL_AMOUNT °C; true, если температура изменилась. */
    public static boolean cool(ItemStack stack) {
        int heat = heat(stack);
        if (heat <= 0) {
            return false;
        }
        setHeat(stack, heat - COOL_AMOUNT);
        return true;
    }

    /** Настолько ли предмет горячий, что его нельзя держать без щипцов. */
    public static boolean isHot(ItemStack stack) {
        return heat(stack) > HOT_TEMPERATURE;
    }

    /** Достаточно ли кувшин горячий, чтобы лить уже расплавленный металл. */
    public static boolean canPour(ItemStack jug) {
        Molten molten = molten(jug);
        return molten != null && heat(jug) >= molten.metal().meltingPoint();
    }

    /** Температура, до которой нужно греть кувшин: для жидкого металла — его температура плавления. */
    public static int requiredTemperature(ItemStack jug) {
        Molten molten = molten(jug);
        if (molten != null) {
            return molten.metal().meltingPoint();
        }
        return Smelting.requiredTemperature(contents(jug));
    }

    /** Без печи кувшин остывает сам: COOL_AMOUNT °C в секунду. */
    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity entity, int slot, boolean selected) {
        int heat = heat(stack);
        if (heat > BURN_TEMPERATURE && !level.isClientSide) {
            burnNonMetals(stack);
        }
        if (heat <= 0 || level.isClientSide || level.getGameTime() % COOL_EVERY != 0) {
            return;
        }
        setHeat(stack, heat - COOL_AMOUNT);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        Molten molten = molten(stack);
        if (molten != null) {
            tooltip.add(molten.describe().withStyle(ChatFormatting.GOLD));
        } else {
            List<ItemStack> items = contents(stack);
            if (items.stream().anyMatch(Smelting::melts)) {
                if (Smelting.hasForeign(items)) {
                    tooltip.add(Component.translatable("tooltip.trailcraft.jug.foreign").withStyle(ChatFormatting.GRAY));
                } else {
                    Optional<Molten> result = Smelting.melt(items);
                    tooltip.add(result.map(m -> Component.translatable("tooltip.trailcraft.jug.result", m.describe())
                                    .withStyle(ChatFormatting.GOLD))
                            .orElseGet(() -> Component.translatable("tooltip.trailcraft.jug.no_alloy")
                                    .withStyle(ChatFormatting.GRAY)));
                }
            }
        }
        int heat = heat(stack);
        if (heat > 0) {
            tooltip.add(Component.translatable("tooltip.trailcraft.jug.heat", heat)
                    .withStyle(canPour(stack) ? ChatFormatting.GOLD : ChatFormatting.GRAY));
            if (molten != null && !canPour(stack)) {
                tooltip.add(Component.translatable("tooltip.trailcraft.jug.cold", requiredTemperature(stack))
                        .withStyle(ChatFormatting.GRAY));
            }
        }
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (hand != InteractionHand.MAIN_HAND) {
            return InteractionResultHolder.pass(stack);
        }
        if (!level.isClientSide) {
            player.openMenu(new SimpleMenuProvider((id, inventory, p) -> new JugMenu(id, inventory), stack.getHoverName()));
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }
}
