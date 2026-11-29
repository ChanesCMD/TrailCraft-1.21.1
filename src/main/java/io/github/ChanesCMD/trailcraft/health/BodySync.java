package io.github.ChanesCMD.trailcraft.health;

import io.github.ChanesCMD.trailcraft.TrailCraft;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;

/** Синхронизация HP частей тела на клиент для HUD. */
@EventBusSubscriber(modid = TrailCraft.MODID)
public final class BodySync {
    public static void send(ServerPlayer player) {
        float[] hp = BodyHealth.data(player).hp;
        PacketDistributor.sendToPlayer(player, new BodyPayload(
                hp[BodyHealth.Part.HEAD.ordinal()], hp[BodyHealth.Part.TORSO.ordinal()],
                hp[BodyHealth.Part.LEFT_ARM.ordinal()], hp[BodyHealth.Part.RIGHT_ARM.ordinal()],
                hp[BodyHealth.Part.LEFT_LEG.ordinal()], hp[BodyHealth.Part.RIGHT_LEG.ordinal()]));
    }

    @SubscribeEvent
    public static void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            send(player);
        }
    }

    @SubscribeEvent
    public static void onRespawn(PlayerEvent.PlayerRespawnEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            BodyHealth.reset(player);
            send(player);
        }
    }

    public record BodyPayload(float head, float torso, float leftArm, float rightArm,
                              float leftLeg, float rightLeg) implements CustomPacketPayload {
        public static final Type<BodyPayload> TYPE =
                new Type<>(ResourceLocation.fromNamespaceAndPath(TrailCraft.MODID, "body_health"));
        public static final StreamCodec<ByteBuf, BodyPayload> STREAM_CODEC =
                StreamCodec.composite(
                        ByteBufCodecs.FLOAT, BodyPayload::head,
                        ByteBufCodecs.FLOAT, BodyPayload::torso,
                        ByteBufCodecs.FLOAT, BodyPayload::leftArm,
                        ByteBufCodecs.FLOAT, BodyPayload::rightArm,
                        ByteBufCodecs.FLOAT, BodyPayload::leftLeg,
                        ByteBufCodecs.FLOAT, BodyPayload::rightLeg,
                        BodyPayload::new);

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }
    }

    @EventBusSubscriber(modid = TrailCraft.MODID, bus = EventBusSubscriber.Bus.MOD)
    public static final class ModBus {
        @SubscribeEvent
        public static void onRegisterPayloads(RegisterPayloadHandlersEvent event) {
            event.registrar("1").playToClient(BodyPayload.TYPE, BodyPayload.STREAM_CODEC,
                    (payload, context) -> context.enqueueWork(() -> ClientBodyHealth.set(new float[]{
                            payload.head(), payload.torso(), payload.leftArm(),
                            payload.rightArm(), payload.leftLeg(), payload.rightLeg()})));
        }
    }

    private BodySync() {}
}
