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

/** Куб комнаты, вертикальные линии привата и существующие границы — только с жезлом в руке. */
@EventBusSubscriber(modid = TrailCraft.MODID, value = Dist.CLIENT)
public final class WandOverlay {
    /** Ширина линий привата: треть от обычной. */
    private static final double PRIVATE_LINE_WIDTH = 0.33;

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

        // Существующие приваты — тёмно-синие вертикальные линии по центрам угловых блоков.
        for (LandMapPayload.Area area : ClientLandMap.areas()) {
            if (area.kind() != 2) {
                continue;
            }
            if (Math.abs(area.minX() - player.getX()) > 256 || Math.abs(area.minZ() - player.getZ()) > 256) {
                continue;
            }
            privateLines(buffers, pose, area.minX() + 0.5, area.minZ() + 0.5,
                    area.maxX() + 0.5, area.maxZ() + 0.5,
                    mc.level.getMinBuildHeight(), mc.level.getMaxBuildHeight(),
                    0.10f, 0.25f, 0.65f, 0.55f);
        }

        // Существующие комнаты — синие кубы обычной толщины.
        VertexConsumer lines = buffers.getBuffer(RenderType.lines());
        for (var room : ClientWandState.rooms) {
            if (Math.abs(room.minX() - player.getX()) > 256 || Math.abs(room.minZ() - player.getZ()) > 256) {
                continue;
            }
            LevelRenderer.renderLineBox(pose, lines, room.minX(), room.minY(), room.minZ(),
                    room.maxX() + 1, room.maxY() + 1, room.maxZ() + 1,
                    0.25f, 0.55f, 1.0f, 0.55f);
        }
        buffers.endBatch(RenderType.lines());

        BlockPos first = ClientWandState.first;
        BlockPos second = ClientWandState.second;
        if (ClientWandState.hasFirst && ClientWandState.hasSecond && first != null && second != null) {
            int minX = Math.min(first.getX(), second.getX());
            int maxX = Math.max(first.getX(), second.getX());
            int minZ = Math.min(first.getZ(), second.getZ());
            int maxZ = Math.max(first.getZ(), second.getZ());

            // Приват: центры угловых блоков, тёмный цвет, втрое тоньше, до краёв мира.
            float[] claimColor = ClientWandState.claimValid
                    ? new float[]{0.0f, 0.55f, 0.0f, 0.9f}
                    : new float[]{0.55f, 0.0f, 0.0f, 0.9f};
            privateLines(buffers, pose, minX + 0.5, minZ + 0.5, maxX + 0.5, maxZ + 0.5,
                    mc.level.getMinBuildHeight(), mc.level.getMaxBuildHeight(),
                    claimColor[0], claimColor[1], claimColor[2], claimColor[3]);

            // Комната: обычный яркий куб.
            int roomMinY = Math.min(first.getY(), second.getY());
            int roomMaxY = Math.max(first.getY(), second.getY()) + 1;
            float[] roomColor = ClientWandState.roomValid
                    ? new float[]{0.1f, 1.0f, 0.1f, 0.9f}
                    : new float[]{1.0f, 0.1f, 0.1f, 0.9f};
            lines = buffers.getBuffer(RenderType.lines());
            LevelRenderer.renderLineBox(pose, lines, minX, roomMinY, minZ, maxX + 1, roomMaxY, maxZ + 1,
                    roomColor[0], roomColor[1], roomColor[2], roomColor[3]);
            buffers.endBatch(RenderType.lines());
        }

        pose.popPose();
    }

    /** Четыре отдельные вертикальные линии (LINE_STRIP) — можно задать ширину. */
    private static void privateLines(MultiBufferSource.BufferSource buffers, PoseStack pose,
                                     double minX, double minZ, double maxX, double maxZ,
                                     double minY, double maxY, float r, float g, float b, float a) {
        RenderType type = RenderType.debugLineStrip(PRIVATE_LINE_WIDTH);
        line(buffers, type, pose, minX, minY, minZ, minX, maxY, minZ, r, g, b, a);
        line(buffers, type, pose, maxX, minY, minZ, maxX, maxY, minZ, r, g, b, a);
        line(buffers, type, pose, minX, minY, maxZ, minX, maxY, maxZ, r, g, b, a);
        line(buffers, type, pose, maxX, minY, maxZ, maxX, maxY, maxZ, r, g, b, a);
    }

    private static void line(MultiBufferSource.BufferSource buffers, RenderType type, PoseStack pose,
                             double x1, double y1, double z1, double x2, double y2, double z2,
                             float r, float g, float b, float a) {
        VertexConsumer vc = buffers.getBuffer(type);
        PoseStack.Pose last = pose.last();
        vc.addVertex(last, (float) x1, (float) y1, (float) z1).setColor(r, g, b, a).setNormal(last, 0, 1, 0);
        vc.addVertex(last, (float) x2, (float) y2, (float) z2).setColor(r, g, b, a).setNormal(last, 0, 1, 0);
        buffers.endBatch(type);
    }

    private static boolean holdingWand(Player player) {
        return player.getMainHandItem().is(ModItems.CLAIM_WAND.get())
                || player.getOffhandItem().is(ModItems.CLAIM_WAND.get());
    }

    private WandOverlay() {}
}
