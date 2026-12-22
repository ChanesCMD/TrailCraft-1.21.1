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
        }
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
