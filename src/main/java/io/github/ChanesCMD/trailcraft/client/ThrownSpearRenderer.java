package io.github.ChanesCMD.trailcraft.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import io.github.ChanesCMD.trailcraft.spear.ThrownSpear;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemDisplayContext;

/**
 * Летящее и лежащее метательное копьё: иконка предмета, развёрнутая остриём по направлению полёта (как стрела:
 * ось +X — вперёд). На иконке остриё смотрит вверх-вправо, а вид FIXED ещё разворачивает её на 180° вокруг Y,
 * поэтому поворот по Z на −135°.
 * <p>
 * Иконка нарисована так, что остриё на 1,02 блока впереди центра (0,64 пикселя иконки × SCALE). Поэтому воткнутое
 * копьё сдвигается назад: в блок входит только остриё (PENETRATION), а не половина древка.
 */
public class ThrownSpearRenderer extends EntityRenderer<ThrownSpear> {
    private static final float SCALE = 1.6f;
    /** Смещение острия от центра иконки в блоках: (30/32 − 0.5, 0.5 − 1/32) по диагонали, длина × SCALE. */
    private static final float TIP_AHEAD = 0.6409f * SCALE;
    /**
     * Насколько остриё оставляем впереди центра, когда копьё воткнулось. Сам центр стрелы после попадания стоит
     * на 0.05 блока перед гранью (AbstractArrow.onHitBlock отодвигает её назад), поэтому в блок входит ~0.15.
     */
    private static final float PENETRATION = 0.2f;
    private static final float DIAGONAL = 0.70710678f;
    private final ItemRenderer items;

    public ThrownSpearRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.items = context.getItemRenderer();
    }

    @Override
    public void render(ThrownSpear spear, float yaw, float partialTicks, PoseStack pose, MultiBufferSource buffers, int light) {
        pose.pushPose();
        pose.mulPose(Axis.YP.rotationDegrees(Mth.lerp(partialTicks, spear.yRotO, spear.getYRot()) - 90.0f));
        pose.mulPose(Axis.ZP.rotationDegrees(Mth.lerp(partialTicks, spear.xRotO, spear.getXRot()) - 135.0f));
        if (spear.isStuck()) {
            // Сдвиг назад вдоль копья. В системе иконки остриё смотрит в (−x, +y), поэтому назад — в (+x, −y):
            // после поворота на −135° это ровно −X, то есть против полёта.
            float back = (TIP_AHEAD - PENETRATION) * DIAGONAL;
            pose.translate(back, -back, 0);
        }
        pose.scale(SCALE, SCALE, SCALE);
        items.renderStatic(spear.getItem(), ItemDisplayContext.FIXED, light, OverlayTexture.NO_OVERLAY, pose, buffers,
                spear.level(), spear.getId());
        pose.popPose();
        super.render(spear, yaw, partialTicks, pose, buffers, light);
    }

    @Override
    public ResourceLocation getTextureLocation(ThrownSpear spear) {
        return TextureAtlas.LOCATION_BLOCKS;
    }
}
