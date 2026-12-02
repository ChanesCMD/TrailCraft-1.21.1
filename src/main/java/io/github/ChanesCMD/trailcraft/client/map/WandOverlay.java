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

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** Куб комнаты, толстые линии привата и пунктирные контуры земель — только с жезлом в руке. */
@EventBusSubscriber(modid = TrailCraft.MODID, value = Dist.CLIENT)
public final class WandOverlay {
    private static final int PRIVATE_PIXELS = 2;
    private static final int ROOM_PIXELS = 1;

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

        // Толстые линии рисуем узкими залитыми коробками: ширина GL-линии в Minecraft не работает.
        VertexConsumer thick = buffers.getBuffer(RenderType.debugFilledBox());
        drawTerritoryDashes(thick, pose, cam, player);
        drawPrivateClaims(thick, pose, cam, player);

        BlockPos first = ClientWandState.first;
        BlockPos second = ClientWandState.second;
        if (ClientWandState.hasFirst && ClientWandState.hasSecond && first != null && second != null) {
            int minX = Math.min(first.getX(), second.getX());
            int maxX = Math.max(first.getX(), second.getX());
            int minZ = Math.min(first.getZ(), second.getZ());
            int maxZ = Math.max(first.getZ(), second.getZ());

            float[] claimColor = ClientWandState.claimValid
                    ? new float[]{0.0f, 0.55f, 0.0f, 0.9f}
                    : new float[]{0.55f, 0.0f, 0.0f, 0.9f};
            verticals(thick, pose, cam, minX, minZ, maxX + 1, maxZ + 1,
                    mc.level.getMinBuildHeight(), mc.level.getMaxBuildHeight(),
                    PRIVATE_PIXELS, claimColor[0], claimColor[1], claimColor[2], claimColor[3]);

            int roomMinY = Math.min(first.getY(), second.getY());
            int roomMaxY = Math.max(first.getY(), second.getY()) + 1;
            float[] roomColor = ClientWandState.roomValid
                    ? new float[]{0.1f, 1.0f, 0.1f, 0.9f}
                    : new float[]{1.0f, 0.1f, 0.1f, 0.9f};
            roomBox(thick, pose, cam, minX, roomMinY, minZ, maxX + 1, roomMaxY, maxZ + 1,
                    roomColor[0], roomColor[1], roomColor[2], roomColor[3]);
        }

        // Существующие комнаты — 1 пиксель.
        for (var room : ClientWandState.rooms) {
            if (Math.abs(room.minX() - player.getX()) > 256 || Math.abs(room.minZ() - player.getZ()) > 256) {
                continue;
            }
            roomBox(thick, pose, cam, room.minX(), room.minY(), room.minZ(),
                    room.maxX() + 1, room.maxY() + 1, room.maxZ() + 1,
                    0.25f, 0.55f, 1.0f, 0.55f);
        }
        buffers.endBatch(RenderType.debugFilledBox());

        pose.popPose();
    }

    private static void drawPrivateClaims(VertexConsumer thick, PoseStack pose, Vec3 cam, Player player) {
        for (LandMapPayload.Area area : ClientLandMap.areas()) {
            if (area.kind() != 2) {
                continue;
            }
            if (Math.abs(area.minX() - player.getX()) > 256 || Math.abs(area.minZ() - player.getZ()) > 256) {
                continue;
            }
            verticals(thick, pose, cam, area.minX(), area.minZ(), area.maxX() + 1, area.maxZ() + 1,
                    player.level().getMinBuildHeight(), player.level().getMaxBuildHeight(),
                    PRIVATE_PIXELS, 0.10f, 0.25f, 0.65f, 0.55f);
        }
    }

    /** Внешние контуры городов (фиолетовый, 3 px, 6 px штрих) и государств (оранжевый, 4 px, 8 px штрих) по земле. */
    private static void drawTerritoryDashes(VertexConsumer thick, PoseStack pose, Vec3 cam, Player player) {
        Level level = player.level();
        Map<String, List<LandMapPayload.Area>> groups = new HashMap<>();
        for (LandMapPayload.Area area : ClientLandMap.areas()) {
            if (area.kind() == 0 || area.kind() == 1) {
                groups.computeIfAbsent(area.kind() + ":" + area.group(), k -> new ArrayList<>()).add(area);
            }
        }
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
                int pixels = city ? 3 : 4;
                int dashPixels = city ? 6 : 8;
                float r = city ? 0.65f : 1.0f;
                float g = city ? 0.25f : 0.55f;
                float b = city ? 1.0f : 0.05f;
                int x1 = area.minX(), z1 = area.minZ();
                int x2 = area.maxX() + 1, z2 = area.maxZ() + 1;
                if (!cells.contains(key(area.minX(), area.minZ() - size))) {
                    groundDashes(thick, pose, level, cam, x1, z1, x2, z1, pixels, dashPixels, r, g, b);
                }
                if (!cells.contains(key(area.minX(), area.minZ() + size))) {
                    groundDashes(thick, pose, level, cam, x1, z2, x2, z2, pixels, dashPixels, r, g, b);
                }
                if (!cells.contains(key(area.minX() - size, area.minZ()))) {
                    groundDashes(thick, pose, level, cam, x1, z1, x1, z2, pixels, dashPixels, r, g, b);
                }
                if (!cells.contains(key(area.minX() + size, area.minZ()))) {
                    groundDashes(thick, pose, level, cam, x2, z1, x2, z2, pixels, dashPixels, r, g, b);
                }
            }
        }
    }

    private static void groundDashes(VertexConsumer thick, PoseStack pose, Level level, Vec3 cam,
                                     double x1, double z1, double x2, double z2,
                                     int pixels, int dashPixels, float r, float g, float b) {
        double length = Math.hypot(x2 - x1, z2 - z1);
        if (length < 0.01) {
            return;
        }
        double midX = (x1 + x2) / 2.0, midZ = (z1 + z2) / 2.0;
        Integer midY = surfaceY(level, Mth.floor(midX), Mth.floor(midZ));
        if (midY == null) {
            return;
        }
        double y = midY + 0.35;
        double pxPerBlock = pixelsPerBlock(cam, midX, y, midZ);
        double dash = Mth.clamp(dashPixels / Math.max(0.05, pxPerBlock), 0.15, 3.0);
        double halfWidth = Math.max(0.02, pixels / pxPerBlock / 2.0);
        double halfHeight = Math.max(0.22, halfWidth);
        double step = dash * 2.0;
        for (double t = 0; t < length; t += step) {
            double e = Math.min(length, t + dash);
            double ax = x1 + (x2 - x1) * (t / length);
            double az = z1 + (z2 - z1) * (t / length);
            double bx = x1 + (x2 - x1) * (e / length);
            double bz = z1 + (z2 - z1) * (e / length);
            Integer ay = surfaceY(level, Mth.floor(ax), Mth.floor(az));
            Integer by = surfaceY(level, Mth.floor(bx), Mth.floor(bz));
            if (ay == null || by == null) {
                continue;
            }
            double ayD = ay + 0.35;
            double byD = by + 0.35;
            if (Math.abs(bx - ax) > Math.abs(bz - az)) {
                LevelRenderer.addChainedFilledBoxVertices(pose, thick,
                        Math.min(ax, bx), Math.min(ayD, byD) - halfHeight, az - halfWidth,
                        Math.max(ax, bx), Math.max(ayD, byD) + halfHeight, az + halfWidth, r, g, b, 0.95f);
            } else {
                LevelRenderer.addChainedFilledBoxVertices(pose, thick,
                        ax - halfWidth, Math.min(ayD, byD) - halfHeight, Math.min(az, bz),
                        ax + halfWidth, Math.max(ayD, byD) + halfHeight, Math.max(az, bz), r, g, b, 0.95f);
            }
        }
    }

    /** Высота поверхности; null для незагруженного чанка или невалидной heightmap (иначе линия падала на бедрок). */
    private static Integer surfaceY(Level level, int x, int z) {
        if (!level.hasChunk(x >> 4, z >> 4)) {
            return null;
        }
        int y = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
        if (y <= level.getMinBuildHeight() + 1) {
            return null;
        }
        return y;
    }

    private static void roomBox(VertexConsumer thick, PoseStack pose, Vec3 cam,
                                double x1, double y1, double z1, double x2, double y2, double z2,
                                float r, float g, float b, float a) {
        double half = Math.max(0.006, ROOM_PIXELS / pixelsPerBlock(cam,
                (x1 + x2) / 2.0, (y1 + y2) / 2.0, (z1 + z2) / 2.0) / 2.0);
        // 4 ребра по X
        edgeBox(thick, pose, x1, y1, z1, x2, y1, z1, half, r, g, b, a);
        edgeBox(thick, pose, x1, y1, z2, x2, y1, z2, half, r, g, b, a);
        edgeBox(thick, pose, x1, y2, z1, x2, y2, z1, half, r, g, b, a);
        edgeBox(thick, pose, x1, y2, z2, x2, y2, z2, half, r, g, b, a);
        // 4 ребра по Z
        edgeBox(thick, pose, x1, y1, z1, x1, y1, z2, half, r, g, b, a);
        edgeBox(thick, pose, x2, y1, z1, x2, y1, z2, half, r, g, b, a);
        edgeBox(thick, pose, x1, y2, z1, x1, y2, z2, half, r, g, b, a);
        edgeBox(thick, pose, x2, y2, z1, x2, y2, z2, half, r, g, b, a);
        // 4 ребра по Y
        edgeBox(thick, pose, x1, y1, z1, x1, y2, z1, half, r, g, b, a);
        edgeBox(thick, pose, x2, y1, z1, x2, y2, z1, half, r, g, b, a);
        edgeBox(thick, pose, x1, y1, z2, x1, y2, z2, half, r, g, b, a);
        edgeBox(thick, pose, x2, y1, z2, x2, y2, z2, half, r, g, b, a);
    }

    private static void edgeBox(VertexConsumer thick, PoseStack pose,
                                double x1, double y1, double z1, double x2, double y2, double z2,
                                double half, float r, float g, float b, float a) {
        LevelRenderer.addChainedFilledBoxVertices(pose, thick,
                Math.min(x1, x2) - half, Math.min(y1, y2) - half, Math.min(z1, z2) - half,
                Math.max(x1, x2) + half, Math.max(y1, y2) + half, Math.max(z1, z2) + half,
                r, g, b, a);
    }

    private static void verticals(VertexConsumer thick, PoseStack pose, Vec3 cam,
                                  double x1, double z1, double x2, double z2,
                                  double minY, double maxY, int pixels,
                                  float r, float g, float b, float a) {
        // Для толщины берём ближайшую к камере точку линии, а не её середину:
        // иначе у ног линия кажется в разы толще.
        double nearY = Mth.clamp(cam.y, minY, maxY);
        double halfWidth = Math.max(0.008, pixels / pixelsPerBlock(cam, x1, nearY, z1) / 2.0);
        for (double[] corner : new double[][]{{x1, z1}, {x1, z2}, {x2, z1}, {x2, z2}}) {
            LevelRenderer.addChainedFilledBoxVertices(pose, thick,
                    corner[0] - halfWidth, minY, corner[1] - halfWidth,
                    corner[0] + halfWidth, maxY, corner[1] + halfWidth, r, g, b, a);
        }
    }

    private static double pixelsPerBlock(Vec3 cam, double x, double y, double z) {
        double dist = Math.max(1.0, cam.distanceTo(new Vec3(x, y, z)));
        double fov = Math.toRadians(Minecraft.getInstance().options.fov().get());
        return Minecraft.getInstance().getWindow().getHeight() / (2.0 * dist * Math.tan(fov / 2.0));
    }

    private static long key(int x, int z) {
        return ((long) x << 32) ^ (z & 0xFFFFFFFFL);
    }

    private static boolean holdingWand(Player player) {
        return player.getMainHandItem().is(ModItems.CLAIM_WAND.get())
                || player.getOffhandItem().is(ModItems.CLAIM_WAND.get());
    }

    private WandOverlay() {}
}
