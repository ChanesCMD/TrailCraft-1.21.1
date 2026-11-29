package io.github.ChanesCMD.trailcraft.health;

import io.github.ChanesCMD.trailcraft.TrailCraft;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;

/** Синхронизация HP частей тела и КД на клиент для HUD. */
@EventBusSubscriber(modid = TrailCraft.MODID)
public final class BodySync {
    public static void send(ServerPlayer player) {
        BodyHealthData data = BodyHealth.data(player);
        data.hp[BodyHealth.Part.TORSO.ordinal()] = player.getHealth();
        PacketDistributor.sendToPlayer(player, new BodyPayload(
                data.hp[BodyHealth.Part.HEAD.ordinal()], data.hp[BodyHealth.Part.TORSO.ordinal()],
                data.hp[BodyHealth.Part.LEFT_ARM.ordinal()], data.hp[BodyHealth.Part.RIGHT_ARM.ordinal()],
                data.hp[BodyHealth.Part.LEFT_LEG.ordinal()], data.hp[BodyHealth.Part.RIGHT_LEG.ordinal()],
                data.cooldown[BodyHealth.Part.HEAD.ordinal()], data.cooldown[BodyHealth.Part.TORSO.ordinal()],
                data.cooldown[BodyHealth.Part.LEFT_ARM.ordinal()], data.cooldown[BodyHealth.Part.RIGHT_ARM.ordinal()],
                data.cooldown[BodyHealth.Part.LEFT_LEG.ordinal()], data.cooldown[BodyHealth.Part.RIGHT_LEG.ordinal()],
                data.bleedPause[BodyHealth.Part.HEAD.ordinal()], data.bleedPause[BodyHealth.Part.TORSO.ordinal()],
                data.bleedPause[BodyHealth.Part.LEFT_ARM.ordinal()], data.bleedPause[BodyHealth.Part.RIGHT_ARM.ordinal()],
                data.bleedPause[BodyHealth.Part.LEFT_LEG.ordinal()], data.bleedPause[BodyHealth.Part.RIGHT_LEG.ordinal()]));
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
                              float leftLeg, float rightLeg,
                              int headCd, int torsoCd, int leftArmCd, int rightArmCd,
                              int leftLegCd, int rightLegCd,
                              int headBleed, int torsoBleed, int leftArmBleed, int rightArmBleed,
                              int leftLegBleed, int rightLegBleed) implements CustomPacketPayload {
        public static final Type<BodyPayload> TYPE =
                new Type<>(ResourceLocation.fromNamespaceAndPath(TrailCraft.MODID, "body_health"));
        public static final StreamCodec<ByteBuf, BodyPayload> STREAM_CODEC = StreamCodec.of(
                (buf, p) -> {
                    buf.writeFloat(p.head());
                    buf.writeFloat(p.torso());
                    buf.writeFloat(p.leftArm());
                    buf.writeFloat(p.rightArm());
                    buf.writeFloat(p.leftLeg());
                    buf.writeFloat(p.rightLeg());
                    buf.writeInt(p.headCd());
                    buf.writeInt(p.torsoCd());
                    buf.writeInt(p.leftArmCd());
                    buf.writeInt(p.rightArmCd());
                    buf.writeInt(p.leftLegCd());
                    buf.writeInt(p.rightLegCd());
                    buf.writeInt(p.headBleed());
                    buf.writeInt(p.torsoBleed());
                    buf.writeInt(p.leftArmBleed());
                    buf.writeInt(p.rightArmBleed());
                    buf.writeInt(p.leftLegBleed());
                    buf.writeInt(p.rightLegBleed());
                },
                buf -> new BodyPayload(
                        buf.readFloat(), buf.readFloat(), buf.readFloat(), buf.readFloat(),
                        buf.readFloat(), buf.readFloat(),
                        buf.readInt(), buf.readInt(), buf.readInt(), buf.readInt(),
                        buf.readInt(), buf.readInt(),
                        buf.readInt(), buf.readInt(), buf.readInt(), buf.readInt(),
                        buf.readInt(), buf.readInt()));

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
                    (payload, context) -> context.enqueueWork(() -> ClientBodyHealth.set(
                            new float[]{payload.head(), payload.torso(), payload.leftArm(),
                                    payload.rightArm(), payload.leftLeg(), payload.rightLeg()},
                            new int[]{payload.headCd(), payload.torsoCd(), payload.leftArmCd(),
                                    payload.rightArmCd(), payload.leftLegCd(), payload.rightLegCd()},
                            new int[]{payload.headBleed(), payload.torsoBleed(), payload.leftArmBleed(),
                                    payload.rightArmBleed(), payload.leftLegBleed(), payload.rightLegBleed()})));
        }
    }

    private BodySync() {}
}
