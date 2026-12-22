package io.github.ChanesCMD.trailcraft.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import io.github.ChanesCMD.trailcraft.TrailCraft;
import io.github.ChanesCMD.trailcraft.init.ModItems;
import net.minecraft.client.model.HumanoidArmorModel;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

import java.util.List;

/**
 * Одежда из слотов «Тепло» на игроке: плащ, панамка и лапти рисуются слоями брони.
 * Текстуры — 64×32, как у ванильной брони; для чужих игроков список приходит в CosmeticPayload.
 */
public class ClothingLayer extends RenderLayer<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(
            ResourceLocation.fromNamespaceAndPath(TrailCraft.MODID, "clothing"), "main");

    private static final ResourceLocation LEAF_CLOAK = armour("leaf_cloak_layer_1");
    private static final ResourceLocation STRAW_PANAMA = armour("straw_panama_layer_1");
    private static final ResourceLocation BAST_SHOES = armour("bast_shoes_layer_1");
    private static final ResourceLocation LEAF_CLOAK_CAPE = armour("leaf_cloak_cape");
    private static final ResourceLocation STRAW_PANAMA_BRIM = armour("straw_panama_brim");

    private final HumanoidArmorModel<AbstractClientPlayer> model;

    public ClothingLayer(RenderLayerParent<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> parent,
                         EntityModelSet models) {
        super(parent);
        this.model = new HumanoidArmorModel<>(models.bakeLayer(LAYER));
    }

    @Override
    public void render(PoseStack pose, MultiBufferSource buffers, int light, AbstractClientPlayer player,
                       float limbSwing, float limbSwingAmount, float partialTick, float ageInTicks,
                       float netHeadYaw, float headPitch) {
        if (player.isInvisible()) {
            return;
        }
        List<ItemStack> clothing = ClientCosmetics.clothing(player.getId());
        if (clothing.isEmpty()) {
            return;
        }
        getParentModel().copyPropertiesTo(model);
        for (ItemStack stack : clothing) {
            ResourceLocation texture = texture(stack);
            if (texture == null) {
                continue;
            }
            model.setAllVisible(false);
            if (stack.is(ModItems.STRAW_PANAMA.get())) {
                model.head.visible = true;
                model.hat.visible = true;
            } else if (stack.is(ModItems.LEAF_CLOAK.get())) {
                model.body.visible = true;
                model.leftArm.visible = true;
                model.rightArm.visible = true;
            } else {
                model.leftLeg.visible = true;
                model.rightLeg.visible = true;
            }
            VertexConsumer consumer = buffers.getBuffer(RenderType.armorCutoutNoCull(texture));
            model.renderToBuffer(pose, consumer, light, OverlayTexture.NO_OVERLAY, 0xFFFFFFFF);
            if (stack.is(ModItems.LEAF_CLOAK.get())) {
                renderCape(pose, buffers, light);
            } else if (stack.is(ModItems.STRAW_PANAMA.get())) {
                renderBrim(pose, buffers, light);
            }
        }
    }

    /** Длинный задний плащ: плоскость за телом от плеч до голени. */
    private void renderCape(PoseStack pose, MultiBufferSource buffers, int light) {
        pose.pushPose();
        getParentModel().body.translateAndRotate(pose);
        VertexConsumer consumer = buffers.getBuffer(RenderType.entityCutoutNoCull(LEAF_CLOAK_CAPE));
        PoseStack.Pose p = pose.last();
        float x = 4.2f / 16f, z = 2.2f / 16f, top = 0.5f / 16f, bottom = 22f / 16f;
        vertex(consumer, p, -x, top, z, 0f, 0f, light, 0f, 0f, 1f);
        vertex(consumer, p, x, top, z, 1f, 0f, light, 0f, 0f, 1f);
        vertex(consumer, p, x, bottom, z, 1f, 1f, light, 0f, 0f, 1f);
        vertex(consumer, p, -x, bottom, z, 0f, 1f, light, 0f, 0f, 1f);
        pose.popPose();
    }

    /** Поля панамки: плоское кольцо вокруг головы; середина прозрачная, голова проходит сквозь неё. */
    private void renderBrim(PoseStack pose, MultiBufferSource buffers, int light) {
        pose.pushPose();
        getParentModel().head.translateAndRotate(pose);
        VertexConsumer consumer = buffers.getBuffer(RenderType.entityCutoutNoCull(STRAW_PANAMA_BRIM));
        PoseStack.Pose p = pose.last();
        float y = -5.2f / 16f, s = 8f / 16f;
        vertex(consumer, p, -s, y, -s, 0f, 0f, light, 0f, 1f, 0f);
        vertex(consumer, p, s, y, -s, 1f, 0f, light, 0f, 1f, 0f);
        vertex(consumer, p, s, y, s, 1f, 1f, light, 0f, 1f, 0f);
        vertex(consumer, p, -s, y, s, 0f, 1f, light, 0f, 1f, 0f);
        pose.popPose();
    }

    private static void vertex(VertexConsumer consumer, PoseStack.Pose pose, float x, float y, float z,
                               float u, float v, int light, float nx, float ny, float nz) {
        consumer.addVertex(pose, x, y, z)
                .setColor(0xFFFFFFFF)
                .setUv(u, v)
                .setOverlay(OverlayTexture.NO_OVERLAY)
                .setLight(light)
                .setNormal(pose, nx, ny, nz);
    }

    private static ResourceLocation texture(ItemStack stack) {
        if (stack.is(ModItems.LEAF_CLOAK.get())) {
            return LEAF_CLOAK;
        }
        if (stack.is(ModItems.STRAW_PANAMA.get())) {
            return STRAW_PANAMA;
        }
        if (stack.is(ModItems.BAST_SHOES.get())) {
            return BAST_SHOES;
        }
        return null;
    }

    private static ResourceLocation armour(String name) {
        return ResourceLocation.fromNamespaceAndPath(TrailCraft.MODID, "textures/models/armor/" + name + ".png");
    }
}
