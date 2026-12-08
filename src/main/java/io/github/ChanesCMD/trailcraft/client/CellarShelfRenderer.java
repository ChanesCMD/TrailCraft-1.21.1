package io.github.ChanesCMD.trailcraft.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import io.github.ChanesCMD.trailcraft.block.CellarShelfBlock;
import io.github.ChanesCMD.trailcraft.block.entity.CellarShelfBlockEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

/** Рисует 6 стаков на лицевой стороне полки. */
public class CellarShelfRenderer implements BlockEntityRenderer<CellarShelfBlockEntity> {
    public CellarShelfRenderer(BlockEntityRendererProvider.Context context) {}

    @Override
    public void render(CellarShelfBlockEntity shelf, float partialTick, PoseStack pose, MultiBufferSource buffers,
                       int packedLight, int packedOverlay) {
        Direction facing = shelf.getBlockState().getValue(CellarShelfBlock.FACING);
        float yRot = switch (facing) {
            case NORTH -> 0f;
            case SOUTH -> 180f;
            case EAST -> -90f;
            default -> 90f;
        };
        pose.pushPose();
        pose.translate(0.5, 0.5, 0.5);
        pose.mulPose(Axis.YP.rotationDegrees(yRot));
        for (int slot = 0; slot < CellarShelfBlockEntity.SLOTS; slot++) {
            ItemStack stack = shelf.getStack(slot);
            if (stack.isEmpty()) continue;
            int col = slot % 3;
            int row = slot / 3;
            pose.pushPose();
            pose.translate((col - 1) * 0.27, (0.5 - row) * 0.28, -0.31);
            pose.scale(0.26f, 0.26f, 0.26f);
            Minecraft.getInstance().getItemRenderer().renderStatic(stack, ItemDisplayContext.FIXED,
                    packedLight, packedOverlay, pose, buffers, shelf.getLevel(), slot);
            pose.popPose();
        }
        pose.popPose();
    }
}
