package io.github.ChanesCMD.trailcraft.inventory;

import com.mojang.brigadier.arguments.LongArgumentType;
import io.github.ChanesCMD.trailcraft.TrailCraft;
import io.github.ChanesCMD.trailcraft.block.entity.GraveBlockEntity;
import io.github.ChanesCMD.trailcraft.init.ModAttachments;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import net.minecraft.world.level.levelgen.Heightmap;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * /tomb — список последних смертей с кнопками «телепорт» и «забрать».
 * В отличие от окна журнала, умеет удалённо вынимать вещи из могилы; перед этим чанк могилы
 * принудительно загружается, поэтому она работает и в невыгруженном месте, а слоты могилы очищаются.
 */
@EventBusSubscriber(modid = TrailCraft.MODID)
public final class TombCommand {
    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("dd.MM HH:mm");

    @SubscribeEvent
    public static void onRegisterCommands(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("tomb")
                .executes(TombCommand::list)
                .then(Commands.literal("tp")
                        .then(Commands.argument("time", LongArgumentType.longArg())
                                .executes(ctx -> teleport(ctx.getSource(), LongArgumentType.getLong(ctx, "time")))))
                .then(Commands.literal("take")
                        .then(Commands.argument("time", LongArgumentType.longArg())
                                .executes(ctx -> take(ctx.getSource(), LongArgumentType.getLong(ctx, "time"))))));
    }

    private static int list(com.mojang.brigadier.context.CommandContext<CommandSourceStack> ctx) {
        CommandSourceStack source = ctx.getSource();
        ServerPlayer player;
        try {
            player = source.getPlayerOrException();
        } catch (Exception e) {
            source.sendFailure(Component.translatable("commands.trailcraft.tomb.player_only"));
            return 0;
        }
        List<DeathRecord> records = new ArrayList<>(player.getData(ModAttachments.DEATH_LOG));
        if (records.isEmpty()) {
            source.sendSuccess(() -> Component.translatable("commands.trailcraft.tomb.empty"), false);
            return 0;
        }
        int shown = 0;
        for (int i = records.size() - 1; i >= 0 && shown < 10; i--, shown++) {
            DeathRecord record = records.get(i);
            String time = TIME.format(Instant.ofEpochMilli(record.time()).atZone(ZoneId.systemDefault()));
            Component line = Component.literal("#" + (shown + 1) + " " + time + " " + record.dimension()
                            + " " + record.pos().toShortString() + " ")
                    .append(button("[TP]", "/tomb tp " + record.time(), 0x55FF55))
                    .append(Component.literal(" "))
                    .append(button("[Забрать]", "/tomb take " + record.time(), 0xFFAA55));
            source.sendSuccess(() -> line, false);
        }
        return shown;
    }

    private static Component button(String label, String command, int color) {
        return Component.literal(label).withStyle(Style.EMPTY
                .withColor(color)
                .withClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, command)));
    }

    private static int teleport(CommandSourceStack source, long time) {
        ServerPlayer player;
        try {
            player = source.getPlayerOrException();
        } catch (Exception e) {
            source.sendFailure(Component.translatable("commands.trailcraft.tomb.player_only"));
            return 0;
        }
        DeathRecord record = find(player, time);
        if (record == null) {
            source.sendFailure(Component.translatable("commands.trailcraft.tomb.not_found"));
            return 0;
        }
        ServerLevel target = level(source, record);
        if (target == null) {
            source.sendFailure(Component.translatable("commands.trailcraft.tomb.bad_dimension"));
            return 0;
        }
        BlockPos pos = record.pos();
        target.getChunk(pos.getX() >> 4, pos.getZ() >> 4, ChunkStatus.FULL, true);
        int y = Math.max(pos.getY() + 1,
                target.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, pos.getX(), pos.getZ()));
        player.teleportTo(target, pos.getX() + 0.5, y, pos.getZ() + 0.5, player.getYRot(), player.getXRot());
        source.sendSuccess(() -> Component.translatable("commands.trailcraft.tomb.teleported",
                pos.getX(), y, pos.getZ()), false);
        return 1;
    }

    private static int take(CommandSourceStack source, long time) {
        ServerPlayer player;
        try {
            player = source.getPlayerOrException();
        } catch (Exception e) {
            source.sendFailure(Component.translatable("commands.trailcraft.tomb.player_only"));
            return 0;
        }
        DeathRecord record = find(player, time);
        if (record == null) {
            source.sendFailure(Component.translatable("commands.trailcraft.tomb.not_found"));
            return 0;
        }
        ServerLevel target = level(source, record);
        if (target == null) {
            source.sendFailure(Component.translatable("commands.trailcraft.tomb.bad_dimension"));
            return 0;
        }
        BlockPos pos = record.pos();
        target.getChunk(pos.getX() >> 4, pos.getZ() >> 4, ChunkStatus.FULL, true);
        BlockEntity blockEntity = target.getBlockEntity(pos);
        if (!(blockEntity instanceof GraveBlockEntity grave)) {
            source.sendFailure(Component.translatable("commands.trailcraft.tomb.gone"));
            return 0;
        }
        if (!grave.isOwner(player)) {
            source.sendFailure(Component.translatable("commands.trailcraft.tomb.not_owner"));
            return 0;
        }

        boolean hadBackpack = grave.hasBackpack();
        List<ItemStack> stacks = new ArrayList<>();
        for (int i = 0; i < grave.getContainerSize(); i++) {
            ItemStack stack = grave.getItem(i);
            if (!stack.isEmpty()) {
                stacks.add(stack.copy());
                grave.setItem(i, ItemStack.EMPTY);
            }
        }
        if (stacks.isEmpty()) {
            source.sendFailure(Component.translatable("commands.trailcraft.tomb.empty_grave"));
            return 0;
        }
        // Сначала очистили могилу, потом выдаём: даже при полном инвентаре вещи не останутся в ней.
        grave.setChanged();
        if (hadBackpack) {
            grave.markBackpackTaken(player);
        }
        int count = 0;
        for (ItemStack stack : stacks) {
            ItemStack copy = stack.copy();
            if (!player.getInventory().add(copy) && !copy.isEmpty()) {
                player.drop(copy, false);
            }
            count += stack.getCount();
        }
        int taken = count;
        source.sendSuccess(() -> Component.translatable("commands.trailcraft.tomb.taken", taken), false);
        return 1;
    }

    private static DeathRecord find(ServerPlayer player, long time) {
        for (DeathRecord record : player.getData(ModAttachments.DEATH_LOG)) {
            if (record.time() == time) {
                return record;
            }
        }
        return null;
    }

    private static ServerLevel level(CommandSourceStack source, DeathRecord record) {
        ResourceLocation id = ResourceLocation.tryParse(record.dimension());
        if (id == null) {
            return null;
        }
        return source.getServer().getLevel(ResourceKey.create(Registries.DIMENSION, id));
    }

    private TombCommand() {}
}
