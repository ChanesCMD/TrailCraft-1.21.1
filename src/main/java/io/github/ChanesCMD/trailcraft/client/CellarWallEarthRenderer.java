package io.github.ChanesCMD.trailcraft.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import io.github.ChanesCMD.trailcraft.TrailCraft;
import io.github.ChanesCMD.trailcraft.block.entity.CellarWallEarthBlockEntity;
import io.github.ChanesCMD.trailcraft.init.ModBlocks;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.model.data.ModelData;

/**
 * Рисует землю в обрешётке: саму почву моделью исходного блока и деревянную рамку
 * поверх граней. Рамка соединяется с соседними земляными блоками (как CTM): у общих
 * внутренних краёв линий нет, у внешнего края и у вогнутых углов — есть.
 */
public class CellarWallEarthRenderer implements BlockEntityRenderer<CellarWallEarthBlockEntity> {
    private record Face(Direction normal, Direction up, Direction left) {}

    private static final Face[] FACES = {
            new Face(Direction.NORTH, Direction.UP, Direction.EAST),
            new Face(Direction.SOUTH, Direction.UP, Direction.WEST),
            new Face(Direction.EAST, Direction.UP, Direction.SOUTH),
            new Face(Direction.WEST, Direction.UP, Direction.NORTH),
            new Face(Direction.UP, Direction.NORTH, Direction.WEST),
            new Face(Direction.DOWN, Direction.SOUTH, Direction.EAST),
    };

    public CellarWallEarthRenderer(BlockEntityRendererProvider.Context context) {}

    @Override
    public void render(CellarWallEarthBlockEntity be, float partialTick, PoseStack pose, MultiBufferSource buffers,
                       int light, int overlay) {
        Level level = be.getLevel();
        BlockState source = be.sourceState();
        Minecraft.getInstance().getBlockRenderer().renderSingleBlock(source, pose, buffers, light,
                overlay, ModelData.EMPTY, RenderType.cutout());

        BlockPos pos = be.getBlockPos();
        if (level == null) {
            return;
        }
        PoseStack.Pose last = pose.last();
        for (Face face : FACES) {
            drawFace(level, pos, face, last, buffers, light);
        }
    }

    private static void drawFace(Level level, BlockPos pos, Face face, PoseStack.Pose pose,
                                 MultiBufferSource buffers, int light) {
        boolean topSame = same(level, pos.relative(face.up));
        boolean bottomSame = same(level, pos.relative(face.up.getOpposite()));
        boolean leftSame = same(level, pos.relative(face.left));
        boolean rightSame = same(level, pos.relative(face.left.getOpposite()));

        String name = frameName(!topSame, !rightSame, !bottomSame, !leftSame);
        if (!name.equals("frame_empty")) {
            quad(buffers.getBuffer(RenderType.entityCutoutNoCull(texture(name))), pose, face, light);
        }

        // Вогнутые углы: обе соседние стороны соединены, а диагональный блок отсутствует.
        boolean tl = topSame && leftSame && !same(level, pos.relative(face.up).relative(face.left));
        boolean tr = topSame && rightSame && !same(level, pos.relative(face.up).relative(face.left.getOpposite()));
        boolean bl = bottomSame && leftSame && !same(level, pos.relative(face.up.getOpposite()).relative(face.left));
        boolean br = bottomSame && rightSame
                && !same(level, pos.relative(face.up.getOpposite()).relative(face.left.getOpposite()));
        if (tl) {
            quad(buffers.getBuffer(RenderType.entityCutoutNoCull(inner("inner_tl"))), pose, face, light);
        }
        if (tr) {
            quad(buffers.getBuffer(RenderType.entityCutoutNoCull(inner("inner_tr"))), pose, face, light);
        }
        if (bl) {
            quad(buffers.getBuffer(RenderType.entityCutoutNoCull(inner("inner_bl"))), pose, face, light);
        }
        if (br) {
            quad(buffers.getBuffer(RenderType.entityCutoutNoCull(inner("inner_br"))), pose, face, light);
        }
    }

    private static String frameName(boolean top, boolean right, boolean bottom, boolean left) {
        if (!top && !right && !bottom && !left) {
            return "frame_empty";
        }
        StringBuilder name = new StringBuilder("frame");
        if (top) {
            name.append("_top");
        }
        if (right) {
            name.append("_right");
        }
        if (bottom) {
            name.append("_bottom");
        }
        if (left) {
            name.append("_left");
        }
        return name.toString();
    }

    private static boolean same(Level level, BlockPos pos) {
        return level.getBlockState(pos).is(ModBlocks.CELLAR_WALL_EARTH.get());
    }

    private static ResourceLocation texture(String name) {
        return ResourceLocation.fromNamespaceAndPath(TrailCraft.MODID, "textures/block/cellar_frame/" + name + ".png");
    }

    private static ResourceLocation inner(String name) {
        return ResourceLocation.fromNamespaceAndPath(TrailCraft.MODID, "textures/block/cellar_frame/" + name + ".png");
    }

    /** Одна грань с UV 0..1; плоскость чуть снаружи грани, чтобы не спорить с почвой. */
    private static void quad(VertexConsumer consumer, PoseStack.Pose pose, Face face, int light) {
        Vec3 normal = vec(face.normal);
        Vec3 up = vec(face.up);
        Vec3 left = vec(face.left);
        Vec3 center = new Vec3(0.5, 0.5, 0.5).add(normal.scale(0.501));
        Vec3 tl = center.add(up.scale(0.5)).add(left.scale(0.5));
        Vec3 tr = center.add(up.scale(0.5)).add(left.scale(-0.5));
        Vec3 br = center.add(up.scale(-0.5)).add(left.scale(-0.5));
        Vec3 bl = center.add(up.scale(-0.5)).add(left.scale(0.5));
        vertex(consumer, pose, tl, 0f, 0f, face, light);
        vertex(consumer, pose, tr, 1f, 0f, face, light);
        vertex(consumer, pose, br, 1f, 1f, face, light);
        vertex(consumer, pose, bl, 0f, 1f, face, light);
    }

    private static void vertex(VertexConsumer consumer, PoseStack.Pose pose, Vec3 point, float u, float v,
                               Face face, int light) {
        consumer.addVertex(pose, (float) point.x, (float) point.y, (float) point.z)
                .setColor(0xFFFFFFFF)
                .setUv(u, v)
                .setOverlay(OverlayTexture.NO_OVERLAY)
                .setLight(light)
                .setNormal(pose, face.normal.getStepX(), face.normal.getStepY(), face.normal.getStepZ());
    }

    private static Vec3 vec(Direction direction) {
        return new Vec3(direction.getStepX(), direction.getStepY(), direction.getStepZ());
    }
}
