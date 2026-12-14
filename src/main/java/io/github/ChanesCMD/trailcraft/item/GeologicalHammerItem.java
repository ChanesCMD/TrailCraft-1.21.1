package io.github.ChanesCMD.trailcraft.item;

import io.github.ChanesCMD.trailcraft.TrailCraft;
import io.github.ChanesCMD.trailcraft.block.OreBlock;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Геологический молоток, как кирка геолога в TFC: ПКМ по блоку — что вокруг (сообщения только этому игроку в чат).
 * Медный — в кубе ±{@link Tier#COPPER} блоков какая руда чаще всего и сколько (следы, немного, средне, много,
 * очень много — {@link #AMOUNTS}). Железный — все руды в кубе ±{@link Tier#IRON} и направление к ближайшей жиле
 * каждой (одно из шести). Стальной — тот же список без направлений и метки на блоках руды: над блоком видна иконка
 * того, что с него выпадет (client/OreHighlightOverlay, item/OreHighlightPayload).
 * По самой руде — какая это руда и в какой породе. Тратит прочность, между ударами — перерыв своего материала
 * ({@link Tier#cooldown}).
 */
public class GeologicalHammerItem extends Item {
    /** Сколько тиков стальной молоток держит метки на руде. */
    public static final int MARK_TICKS = 80;
    /** Сколько блоков руды нужно для «немного», «средне», «много», «очень много»; меньше первого — «следы». */
    private static final int[] AMOUNTS = {5, 10, 20, 40};
    private static final String[] AMOUNT_KEYS = {"traces", "small", "medium", "large", "very_large"};
    private static final String CHAT = "item.trailcraft.geological_hammer.";

    /** Материал головки: радиус поиска, прочность, перерыв между ударами и подсказка. */
    public enum Tier {
        COPPER(12, 128, 60, CHAT + "desc"),
        IRON(14, 250, 120, CHAT + "desc_iron"),
        STEEL(14, 700, 180, CHAT + "desc_steel");

        public final int radius;
        public final int durability;
        /** Перерыв между ударами в тиках: 3, 6 и 9 секунд. */
        public final int cooldown;
        private final String desc;

        Tier(int radius, int durability, int cooldown, String desc) {
            this.radius = radius;
            this.durability = durability;
            this.cooldown = cooldown;
            this.desc = desc;
        }
    }

    private final Tier tier;

    public GeologicalHammerItem(Properties properties, Tier tier) {
        super(properties);
        this.tier = tier;
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        Player player = context.getPlayer();
        if (player == null) {
            return InteractionResult.PASS;
        }
        if (level.isClientSide) {
            return InteractionResult.SUCCESS;
        }
        if (player.getCooldowns().isOnCooldown(this)) {
            return InteractionResult.FAIL;
        }
        BlockPos pos = context.getClickedPos();
        BlockState clicked = level.getBlockState(pos);
        player.getCooldowns().addCooldown(this, tier.cooldown);
        context.getItemInHand().hurtAndBreak(1, player, LivingEntity.getSlotForHand(context.getHand()));
        level.playSound(null, pos, clicked.getSoundType(level, pos, player).getHitSound(), SoundSource.PLAYERS, 1.0f, 1.2f);
        report(player, level, pos, clicked);
        return InteractionResult.CONSUME;
    }

    /** Всё в чат только этому игроку: getName() блока — название руды, как в подсказке блока. */
    private void report(Player player, Level level, BlockPos pos, BlockState clicked) {
        boolean onOre = clicked.getBlock() instanceof OreBlock;
        if (onOre) {
            OreBlock ore = (OreBlock) clicked.getBlock();
            player.sendSystemMessage(Component.translatable(CHAT + "this",
                    ore.getName(), ore.rock(clicked).block().getName()));
        }
        switch (tier) {
            case COPPER -> {
                if (!onOre) {
                    player.sendSystemMessage(best(level, pos));
                }
            }
            case IRON, STEEL -> all(player, level, pos, tier == Tier.IRON);
        }
    }

    /** Медный: самая частая руда и её количество словами. */
    private static Component best(Level level, BlockPos pos) {
        Map<Block, Integer> counts = new HashMap<>();
        for (BlockPos p : BlockPos.betweenClosed(pos.offset(-Tier.COPPER.radius, -Tier.COPPER.radius, -Tier.COPPER.radius),
                pos.offset(Tier.COPPER.radius, Tier.COPPER.radius, Tier.COPPER.radius))) {
            if (level.isLoaded(p) && level.getBlockState(p).getBlock() instanceof OreBlock ore) {
                counts.merge(ore, 1, Integer::sum);
            }
        }
        var best = counts.entrySet().stream().max(Map.Entry.comparingByValue());
        if (best.isEmpty()) {
            return Component.translatable(CHAT + "nothing");
        }
        int amount = 0;
        while (amount < AMOUNTS.length && best.get().getValue() >= AMOUNTS[amount]) {
            amount++;
        }
        return Component.translatable(CHAT + "found",
                Component.translatable(CHAT + AMOUNT_KEYS[amount]), best.get().getKey().getName());
    }

    /** Железный и стальной: все руды в кубе, по каждой — сколько и (железный) куда копать; стальной ещё и метки. */
    private void all(Player player, Level level, BlockPos pos, boolean directions) {
        int radius = tier.radius;
        BlockPos origin = player.blockPosition();
        Map<OreBlock, Found> found = new HashMap<>();
        List<BlockPos> blocks = new ArrayList<>();
        for (BlockPos p : BlockPos.betweenClosed(pos.offset(-radius, -radius, -radius), pos.offset(radius, radius, radius))) {
            if (!level.isLoaded(p) || !(level.getBlockState(p).getBlock() instanceof OreBlock ore)) {
                continue;
            }
            Found entry = found.computeIfAbsent(ore, k -> new Found(ore));
            entry.count++;
            double distance = p.distSqr(origin);
            if (distance < entry.nearestDistance) {
                entry.nearestDistance = distance;
                entry.nearest = p.immutable();
            }
            if (tier == Tier.STEEL) {
                blocks.add(p.immutable());
            }
        }
        if (found.isEmpty()) {
            player.sendSystemMessage(Component.translatable(CHAT + "nothing"));
            if (tier == Tier.STEEL) {
                PacketDistributor.sendToPlayer((net.minecraft.server.level.ServerPlayer) player,
                        new OreHighlightPayload(List.of(), List.of(), 0));
            }
            return;
        }
        List<Found> all = new ArrayList<>(found.values());
        all.sort(Comparator.comparingInt((Found f) -> f.count).reversed()
                .thenComparing(f -> f.ore.getName().getString()));
        player.sendSystemMessage(Component.translatable(CHAT + "header", radius).withStyle(ChatFormatting.GRAY));
        for (Found entry : all) {
            if (directions) {
                player.sendSystemMessage(Component.translatable(CHAT + "line_dir",
                        entry.ore.getName(), entry.count, direction(entry.nearest, origin)));
            } else {
                player.sendSystemMessage(Component.translatable(CHAT + "line", entry.ore.getName(), entry.count));
            }
        }
        if (tier == Tier.STEEL) {
            highlight(player, level, blocks, origin);
        }
    }

    /** Стальной: отправить игроку блоки руды и иконки дропа — ближайшие первыми, не больше {@link OreHighlightPayload#MAX}. */
    private static void highlight(Player player, Level level, List<BlockPos> blocks, BlockPos origin) {
        blocks.sort(Comparator.comparingDouble(p -> p.distSqr(origin)));
        List<BlockPos> positions = new ArrayList<>();
        List<ItemStack> drops = new ArrayList<>();
        for (BlockPos p : blocks) {
            if (positions.size() >= OreHighlightPayload.MAX) {
                break;
            }
            if (!(level.getBlockState(p).getBlock() instanceof OreBlock ore)) {
                continue;
            }
            ItemStack drop = drop(ore);
            if (drop.isEmpty()) {
                continue;
            }
            positions.add(p.immutable());
            drops.add(drop);
        }
        PacketDistributor.sendToPlayer((net.minecraft.server.level.ServerPlayer) player,
                new OreHighlightPayload(positions, drops, MARK_TICKS));
    }

    private static ItemStack drop(OreBlock ore) {
        String dropId = ore.ore.dropId;
        ResourceLocation id = dropId.contains(":")
                ? ResourceLocation.tryParse(dropId)
                : ResourceLocation.fromNamespaceAndPath(TrailCraft.MODID, dropId);
        if (id == null) {
            return ItemStack.EMPTY;
        }
        Item item = BuiltInRegistries.ITEM.get(id);
        return item == Items.AIR ? ItemStack.EMPTY : item.getDefaultInstance();
    }

    /** Одно из шести направлений к ближайшей руде этого вида (или «здесь», если она в том же блоке). */
    private static Component direction(BlockPos target, BlockPos origin) {
        int dx = target.getX() - origin.getX(), dy = target.getY() - origin.getY(), dz = target.getZ() - origin.getZ();
        if (dx == 0 && dy == 0 && dz == 0) {
            return Component.translatable(CHAT + "dir.here");
        }
        int ax = Math.abs(dx), ay = Math.abs(dy), az = Math.abs(dz);
        String key;
        if (ay >= ax && ay >= az) {
            key = dy > 0 ? "up" : "down";
        } else if (ax >= az) {
            key = dx > 0 ? "east" : "west";
        } else {
            key = dz > 0 ? "south" : "north";
        }
        return Component.translatable(CHAT + "dir." + key);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable(tier.desc, tier.radius).withStyle(ChatFormatting.GRAY));
    }

    /** Найденная руда: сколько блоков и ближайший из них. */
    private static final class Found {
        final OreBlock ore;
        int count;
        BlockPos nearest;
        double nearestDistance = Double.MAX_VALUE;

        Found(OreBlock ore) {
            this.ore = ore;
        }
    }

    @EventBusSubscriber(modid = TrailCraft.MODID, bus = EventBusSubscriber.Bus.MOD)
    public static class ModBus {
        @SubscribeEvent
        public static void onRegisterPayloads(RegisterPayloadHandlersEvent event) {
            event.registrar("1").playToClient(OreHighlightPayload.TYPE, OreHighlightPayload.STREAM_CODEC,
                    (payload, context) -> context.enqueueWork(() ->
                            io.github.ChanesCMD.trailcraft.client.OreHighlightOverlay.receive(payload)));
        }
    }
}
