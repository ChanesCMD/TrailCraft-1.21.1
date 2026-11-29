package io.github.ChanesCMD.trailcraft.item;

import io.github.ChanesCMD.trailcraft.health.BodyHealth;
import io.github.ChanesCMD.trailcraft.health.BodyHealthData;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import java.util.ArrayList;
import java.util.List;

/** Джутовый бинт: останавливает кровотечение случайной руки/ноги на 10 секунд. */
public class JuteBandageItem extends Item {
    public static final int BLEED_PAUSE = 10 * 20;

    public JuteBandageItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (level.isClientSide) {
            return InteractionResultHolder.success(stack);
        }
        if (!(player instanceof ServerPlayer server)) {
            return InteractionResultHolder.pass(stack);
        }
        BodyHealthData data = BodyHealth.data(server);
        List<BodyHealth.Part> bleeding = new ArrayList<>();
        for (BodyHealth.Part part : new BodyHealth.Part[]{
                BodyHealth.Part.LEFT_ARM, BodyHealth.Part.RIGHT_ARM,
                BodyHealth.Part.LEFT_LEG, BodyHealth.Part.RIGHT_LEG}) {
            int i = part.ordinal();
            if (data.hp[i] <= 0f && data.bleedPause[i] <= 0) {
                bleeding.add(part);
            }
        }
        if (bleeding.isEmpty()) {
            server.displayClientMessage(Component.translatable("message.trailcraft.jute_bandage.none"), true);
            return InteractionResultHolder.fail(stack);
        }
        BodyHealth.Part chosen = bleeding.get(server.getRandom().nextInt(bleeding.size()));
        data.bleedPause[chosen.ordinal()] = BLEED_PAUSE;
        if (!server.getAbilities().instabuild) {
            stack.shrink(1);
        }
        server.displayClientMessage(Component.translatable("message.trailcraft.jute_bandage"), true);
        level.playSound(null, server.getX(), server.getY(), server.getZ(),
                SoundEvents.ARMOR_EQUIP_LEATHER, SoundSource.PLAYERS, 0.8f, 1f);
        return InteractionResultHolder.success(stack);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.trailcraft.jute_bandage").withStyle(ChatFormatting.GRAY));
    }
}
