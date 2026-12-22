package io.github.ChanesCMD.trailcraft.item;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

import java.util.List;

/**
 * Лёгкая одежда для жары. Занимает свой слот «Тепло», но защищает зоны тела:
 * голова — {@link #headProtection()}, торс/руки, ноги и ступни — {@link #bodyProtection()}.
 * Работает только при температуре воздуха выше 24 °C и не опускает зону ниже 24 °C.
 */
public class HeatClothingItem extends Item implements ClothingPart {
    private final int part;
    private final int headProtection;
    private final int bodyProtection;

    public HeatClothingItem(Properties properties, int part, int headProtection, int bodyProtection) {
        super(properties.stacksTo(1));
        this.part = part;
        this.headProtection = headProtection;
        this.bodyProtection = bodyProtection;
    }

    @Override
    public int part() {
        return part;
    }

    public int headProtection() {
        return headProtection;
    }

    public int bodyProtection() {
        return bodyProtection;
    }

    public int protectionFor(int zone) {
        return zone == 0 ? headProtection : bodyProtection;
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.trailcraft.heat_clothing", headProtection, bodyProtection)
                .withStyle(ChatFormatting.GRAY));
    }
}
