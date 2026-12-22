package io.github.ChanesCMD.trailcraft.item;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

import java.util.List;

/** Лапти: обувь для слота «Тепло». Защищают ступни от раскалённой земли. */
public class BastShoesItem extends Item implements ClothingPart {
    public BastShoesItem(Properties properties) {
        super(properties.stacksTo(1));
    }

    @Override
    public int part() {
        return 3;
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.trailcraft.bast_shoes").withStyle(ChatFormatting.GRAY));
    }
}
