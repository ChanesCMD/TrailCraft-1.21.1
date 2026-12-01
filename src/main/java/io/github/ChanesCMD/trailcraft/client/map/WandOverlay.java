package io.github.ChanesCMD.trailcraft.client.map;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import io.github.ChanesCMD.trailcraft.TrailCraft;
import io.github.ChanesCMD.trailcraft.init.ModItems;
import io.github.ChanesCMD.trailcraft.land.LandMapPayload;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;

/** Куб комнаты, вертикальные линии привата и существующие приваты синим — только с жезлом в руке. */
@EventBusSubscriber(modid = TrailCraft.MODID, value = Dist.CLIENT)
public final class WandOverlay {
    @SubscribeEvent
    public static void onRenderLevel(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_TRANSLUCENT_BLOCKS) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        Player player = mc.player;
        if (player == null || !holdingWand(player)) {
            return;
        }
        PoseStack pose = event.getPoseStack();
        Vec3 cam = event.getCamera().getPosition();
        MultiBufferSource.BufferSource buffers = mc.renderBuffers().bufferSource();
        pose.pushPose();
        pose.translate(-cam.x, -cam.y, -cam.z);
        VertexConsumer lines = buffers.getBuffer(RenderType.lines());

        // Существующие приваты — синие вертикальные границы.
        for (LandMapPayload.Area area : ClientLandMap.areas()) {
            if (area.kind() != 2) {
                continue;
            }
            if (Math.abs(area.minX() - player.getX()) > 256 || Math.abs(area.minZ() - player.getZ()) > 256) {
                continue;
            }
            box(lines, pose, area.minX(), mc.level.getMinBuildHeight(), area.minZ(),
                    area.maxX() + 1, mc.level.getMaxBuildHeight(), area.maxZ() + 1,
                    0.25f, 0.55f, 1.0f, 0.55f);
        }

        // Существующие комнаты — синие кубы.
        for (var room : ClientWandState.rooms) {
            if (Math.abs(room.minX() - player.getX()) > 256 || Math.abs(room.minZ() - player.getZ()) > 256) {
                continue;
            }
            box(lines, pose, room.minX(), room.minY(), room.minZ(),
                    room.maxX() + 1, room.maxY() + 1, room.maxZ() + 1,
                    0.25f, 0.55f, 1.0f, 0.55f);
        }

        BlockPos first = ClientWandState.first;
        BlockPos second = ClientWandState.second;
        if (ClientWandState.hasFirst && ClientWandState.hasSecond && first != null && second != null) {
            int minX = Math.min(first.getX(), second.getX());
            int maxX = Math.max(first.getX(), second.getX()) + 1;
            int minZ = Math.min(first.getZ(), second.getZ());
            int maxZ = Math.max(first.getZ(), second.getZ()) + 1;
            int minY = mc.level.getMinBuildHeight();
            int maxY = mc.level.getMaxBuildHeight();

            // Приват: углы до краёв мира.
            float[] claimColor = ClientWandState.claimValid
                    ? new float[]{0.1f, 1.0f, 0.1f, 0.9f}
                    : new float[]{1.0f, 0.1f, 0.1f, 0.9f};
            box(lines, pose, minX, minY, minZ, maxX, maxY, maxZ,
                    claimColor[0], claimColor[1], claimColor[2], claimColor[3]);

            // Комната: выбранный куб.
            int roomMinY = Math.min(first.getY(), second.getY());
            int roomMaxY = Math.max(first.getY(), second.getY()) + 1;
            float[] roomColor = ClientWandState.roomValid
                    ? new float[]{0.1f, 1.0f, 0.1f, 0.9f}
                    : new float[]{1.0f, 0.1f, 0.1f, 0.9f};
            box(lines, pose, minX, roomMinY, minZ, maxX, roomMaxY, maxZ,
                    roomColor[0], roomColor[1], roomColor[2], roomColor[3]);
        }

        buffers.endBatch(RenderType.lines());
        pose.popPose();
    }

    private static boolean holdingWand(Player player) {
        return player.getMainHandItem().is(ModItems.CLAIM_WAND.get())
                || player.getOffhandItem().is(ModItems.CLAIM_WAND.get());
    }

    private static void box(VertexConsumer lines, PoseStack pose, double x1, double y1, double z1,
                            double x2, double y2, double z2, float r, float g, float b, float a) {
        LevelRenderer.renderLineBox(pose, lines, x1, y1, z1, x2, y2, z2, r, g, b, a);
    }

    private WandOverlay() {}
}
