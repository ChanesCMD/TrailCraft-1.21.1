package io.github.ChanesCMD.trailcraft.item;

import io.github.ChanesCMD.trailcraft.TrailCraft;
import io.github.ChanesCMD.trailcraft.client.gui.HideScrapingScreen;
import io.github.ChanesCMD.trailcraft.init.ModItems;
import io.netty.buffer.ByteBuf;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

import java.util.List;

/**
 * Сырая шкура (крупная и мелкая): с ножом в другой руке ПКМ открывает мини-игру оскобления
 * (client/gui/HideScrapingScreen). Сервер по её итогу заменяет шкуру выскобленной, нож теряет 1 прочности,
 * а за шкуру без порезов даёт ещё жир (крупной — 1–2, мелкая жира не даёт).
 */
public class RawHideItem extends Item {
    public RawHideItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (hand != InteractionHand.MAIN_HAND || !(player.getOffhandItem().getItem() instanceof KnifeItem)) {
            return InteractionResultHolder.pass(stack);
        }
        if (level.isClientSide) {
            HideScrapingScreen.open();
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.trailcraft.raw_hide").withStyle(ChatFormatting.GRAY));
    }

    /** Сервер: по итогу мини-игры заменить шкуру в руке выскобленной. */
    static void scrape(ServerPlayer player, int cuts) {
        ItemStack hide = player.getMainHandItem();
        if (!(hide.getItem() instanceof RawHideItem) || !(player.getOffhandItem().getItem() instanceof KnifeItem)) {
            return;
        }
        boolean small = hide.is(ModItems.SMALL_RAW_HIDE.get());
        if (!player.getAbilities().instabuild) {
            hide.shrink(1);
            player.getOffhandItem().hurtAndBreak(1, player, EquipmentSlot.OFFHAND);
        }
        give(player, new ItemStack((small ? ModItems.SMALL_SCRAPED_HIDE : ModItems.SCRAPED_HIDE).get()));
        if (!small && cuts <= 0) {
            give(player, new ItemStack(ModItems.FAT.get(), 1 + player.getRandom().nextInt(2)));
        }
        player.level().playSound(null, player.blockPosition(), SoundEvents.SHEEP_SHEAR, SoundSource.PLAYERS, 0.8f, 1.0f);
    }

    private static void give(Player player, ItemStack stack) {
        if (!player.getInventory().add(stack)) {
            player.drop(stack, false);
        }
    }

    /** Клиент → сервер: сколько порезов на шкуре (0 — чисто, будет жир). */
    public record ScrapePayload(int cuts) implements CustomPacketPayload {
        public static final Type<ScrapePayload> TYPE =
                new Type<>(ResourceLocation.fromNamespaceAndPath(TrailCraft.MODID, "hide_scrape"));
        public static final StreamCodec<ByteBuf, ScrapePayload> STREAM_CODEC =
                StreamCodec.composite(ByteBufCodecs.VAR_INT, ScrapePayload::cuts, ScrapePayload::new);

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }
    }

    @EventBusSubscriber(modid = TrailCraft.MODID, bus = EventBusSubscriber.Bus.MOD)
    public static class ModBus {
        @SubscribeEvent
        public static void onRegisterPayloads(RegisterPayloadHandlersEvent event) {
            event.registrar("1").playToServer(ScrapePayload.TYPE, ScrapePayload.STREAM_CODEC,
                    (payload, context) -> context.enqueueWork(() -> {
                        if (context.player() instanceof ServerPlayer player) {
                            scrape(player, payload.cuts());
                        }
                    }));
        }
    }
}
