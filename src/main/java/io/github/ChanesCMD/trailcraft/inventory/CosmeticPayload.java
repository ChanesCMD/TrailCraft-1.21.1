package io.github.ChanesCMD.trailcraft.inventory;

import io.github.ChanesCMD.trailcraft.TrailCraft;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

import java.util.List;

/**
 * Сервер → клиенты: какую косметику показывать на игроке вместо брони и какой рюкзак у него на спине.
 * stacks — 4 предмета косметики (шлем … ботинки; пустой — показывать надетую броню),
 * 4 предмета одежды из слотов «Тепло» (для HUD и отображения на игроке) и рюкзак (пустой — рюкзака нет).
 */
public record CosmeticPayload(int entityId, List<ItemStack> stacks) implements CustomPacketPayload {
    /** Сколько предметов и где в списке рюкзак. */
    public static final int SIZE = 9, CLOTHING = 4, BACKPACK = 8;
    public static final Type<CosmeticPayload> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(TrailCraft.MODID, "cosmetic"));
    public static final StreamCodec<RegistryFriendlyByteBuf, CosmeticPayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, CosmeticPayload::entityId,
            ItemStack.OPTIONAL_STREAM_CODEC.apply(ByteBufCodecs.list(SIZE)), CosmeticPayload::stacks,
            CosmeticPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
