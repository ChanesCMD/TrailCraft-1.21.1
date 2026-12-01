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
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** Куб комнаты, вертикальные линии привата и существующие границы — только с жезлом в руке. */
@EventBusSubscriber(modid = TrailCraft.MODID, value = Dist.CLIENT)
public final class WandOverlay {
    /** Ширина линий привата и комнаты в экранных пикселях. */
    private static final double PRIVATE_LINE_WIDTH = 2.0;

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

        drawTerritoryDashes(buffers, pose, event, player);

        // Существующие приваты — тёмно-синие линии по внешним углам угловых блоков.
        for (LandMapPayload.Area area : ClientLandMap.areas()) {
            if (area.kind() != 2) {
                continue;
            }
            if (Math.abs(area.minX() - player.getX()) > 256 || Math.abs(area.minZ() - player.getZ()) > 256) {
                continue;
            }
            privateLines(buffers, pose, area.minX(), area.minZ(),
                    area.maxX() + 1, area.maxZ() + 1,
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

            // Приват: внешние углы угловых блоков, тёмный цвет, 2 пикселя, до краёв мира.
            float[] claimColor = ClientWandState.claimValid
                    ? new float[]{0.0f, 0.55f, 0.0f, 0.9f}
                    : new float[]{0.55f, 0.0f, 0.0f, 0.9f};
            privateLines(buffers, pose, minX, minZ, maxX + 1, maxZ + 1,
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

    /** Внешние контуры городов (фиолетовый, 3 px, 6 px штрих) и государств (оранжевый, 4 px, 8 px штрих) по земле. */
    private static void drawTerritoryDashes(MultiBufferSource.BufferSource buffers, PoseStack pose,
                                            RenderLevelStageEvent event, Player player) {
        Level level = player.level();
        Map<String, List<LandMapPayload.Area>> groups = new HashMap<>();
        for (LandMapPayload.Area area : ClientLandMap.areas()) {
            if (area.kind() == 0 || area.kind() == 1) {
                groups.computeIfAbsent(area.kind() + ":" + area.group(), k -> new java.util.ArrayList<>()).add(area);
            }
        }
        Vec3 cam = event.getCamera().getPosition();
        for (List<LandMapPayload.Area> group : groups.values()) {
            Set<Long> cells = new HashSet<>();
            for (LandMapPayload.Area area : group) {
                cells.add(key(area.minX(), area.minZ()));
            }
            for (LandMapPayload.Area area : group) {
                int size = area.maxX() - area.minX() + 1;
                double cx = (area.minX() + area.maxX() + 1) / 2.0;
                double cz = (area.minZ() + area.maxZ() + 1) / 2.0;
                if (Math.abs(cx - player.getX()) > 256 || Math.abs(cz - player.getZ()) > 256) {
                    continue;
                }
                boolean city = area.kind() == 1;
                RenderType type = RenderType.debugLineStrip(city ? 3.0 : 4.0);
                float r = city ? 0.65f : 1.0f;
                float g = city ? 0.25f : 0.55f;
                float b = city ? 1.0f : 0.05f;
                int dashPixels = city ? 6 : 8;
                int x1 = area.minX(), z1 = area.minZ();
                int x2 = area.maxX() + 1, z2 = area.maxZ() + 1;
                if (!cells.contains(key(area.minX(), area.minZ() - size))) {
                    groundDashes(buffers, type, pose, level, cam, x1, z1, x2, z1, dashPixels, r, g, b);
                }
                if (!cells.contains(key(area.minX(), area.minZ() + size))) {
                    groundDashes(buffers, type, pose, level, cam, x1, z2, x2, z2, dashPixels, r, g, b);
                }
                if (!cells.contains(key(area.minX() - size, area.minZ()))) {
                    groundDashes(buffers, type, pose, level, cam, x1, z1, x1, z2, dashPixels, r, g, b);
                }
                if (!cells.contains(key(area.minX() + size, area.minZ()))) {
                    groundDashes(buffers, type, pose, level, cam, x2, z1, x2, z2, dashPixels, r, g, b);
                }
            }
        }
    }

    private static void groundDashes(MultiBufferSource.BufferSource buffers, RenderType type, PoseStack pose,
                                     Level level, Vec3 cam, double x1, double z1, double x2, double z2,
                                     int dashPixels, float r, float g, float b) {
        double length = Math.hypot(x2 - x1, z2 - z1);
        if (length < 0.01) {
            return;
        }
        double midX = (x1 + x2) / 2.0, midZ = (z1 + z2) / 2.0;
        double y = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Mth.floor(midX), Mth.floor(midZ)) + 0.04;
        double dist = Math.max(1.0, cam.distanceTo(new Vec3(midX, y, midZ)));
        double fov = Math.toRadians(Minecraft.getInstance().options.fov().get());
        double pxPerBlock = Minecraft.getInstance().getWindow().getHeight() / (2.0 * dist * Math.tan(fov / 2.0));
        double dash = Mth.clamp(dashPixels / Math.max(0.05, pxPerBlock), 0.15, 3.0);
        double step = dash * 2.0;
        for (double t = 0; t < length; t += step) {
            double e = Math.min(length, t + dash);
            double ax = x1 + (x2 - x1) * (t / length);
            double az = z1 + (z2 - z1) * (t / length);
            double bx = x1 + (x2 - x1) * (e / length);
            double bz = z1 + (z2 - z1) * (e / length);
            double ay = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Mth.floor(ax), Mth.floor(az)) + 0.04;
            double by = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Mth.floor(bx), Mth.floor(bz)) + 0.04;
            line(buffers, type, pose, ax, ay, az, bx, by, bz, r, g, b, 0.9f);
        }
    }

    private static long key(int x, int z) {
        return ((long) x << 32) ^ (z & 0xFFFFFFFFL);
    }

    private WandOverlay() {}
}
