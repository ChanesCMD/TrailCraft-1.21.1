package io.github.ChanesCMD.trailcraft.client;

import io.github.ChanesCMD.trailcraft.TrailCraft;
import io.github.ChanesCMD.trailcraft.item.OreHighlightPayload;
import net.minecraft.client.Camera;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.joml.Vector4f;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Метки стального геологического молотка: над каждым блоком руды на экране рисуется иконка того, что с него выпадет
 * (уголь над угольной, магнетит над магнетитной). Приходят от сервера (item/OreHighlightPayload) только тому, кто
 * ударил молотком, и живут столько тиков, сколько пришло в пакете; рисуются в HUD, поэтому видны сквозь стены.
 */
@EventBusSubscriber(modid = TrailCraft.MODID, bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class OreHighlightOverlay {
    private record Mark(BlockPos pos, ItemStack stack) {}

    private static volatile List<Mark> marks = List.of();
    private static long expiresAt;
    private static ClientLevel originLevel;

    /** Пакет от сервера: заменить метки и запомнить, до какого тика их показывать. */
    public static void receive(OreHighlightPayload payload) {
        List<Mark> received = new ArrayList<>();
        int size = Math.min(payload.positions().size(), payload.drops().size());
        for (int i = 0; i < size; i++) {
            if (!payload.drops().get(i).isEmpty()) {
                received.add(new Mark(payload.positions().get(i), payload.drops().get(i)));
            }
        }
        marks = received;
        ClientLevel level = Minecraft.getInstance().level;
        originLevel = level;
        expiresAt = (level == null ? 0 : level.getGameTime()) + Math.max(0, payload.ticks());
    }

    @SubscribeEvent
    public static void onRegisterLayers(RegisterGuiLayersEvent event) {
        event.registerBelow(VanillaGuiLayers.CHAT,
                ResourceLocation.fromNamespaceAndPath(TrailCraft.MODID, "ore_highlights"), OreHighlightOverlay::render);
    }

    private static void render(GuiGraphics g, DeltaTracker delta) {
        Minecraft mc = Minecraft.getInstance();
        ClientLevel level = mc.level;
        List<Mark> shown = marks;
        if (shown.isEmpty() || level == null || level != originLevel || mc.player == null
                || mc.options.hideGui || mc.screen != null) {
            return;
        }
        if (level.getGameTime() > expiresAt) {
            marks = List.of();
            return;
        }
        Camera camera = mc.gameRenderer.getMainCamera();
        if (!camera.isInitialized()) {
            return;
        }
        Vec3 cam = camera.getPosition();
        Matrix4f projection = mc.gameRenderer.getProjectionMatrix(mc.options.fov().get());
        Quaternionf view = camera.rotation().conjugate(new Quaternionf());
        int width = g.guiWidth(), height = g.guiHeight();
        // Дальние иконки рисуем первыми, ближние — поверх: ближняя руда не должна прятаться за дальней.
        List<Mark> ordered = new ArrayList<>(shown);
        ordered.sort(Comparator.comparingDouble((Mark mark) -> Vec3.atCenterOf(mark.pos()).distanceToSqr(cam)).reversed());
        com.mojang.blaze3d.systems.RenderSystem.disableDepthTest();
        try {
            for (Mark mark : ordered) {
                Vec3 rel = Vec3.atCenterOf(mark.pos()).subtract(cam);
                Vector3f inView = rel.toVector3f().rotate(view);
                Vector4f clip = new Vector4f(inView.x, inView.y, inView.z, 1f);
                projection.transform(clip);
                if (clip.w <= 0.1f) {
                    continue;
                }
                float ndcX = clip.x / clip.w, ndcY = clip.y / clip.w;
                if (ndcX < -1f || ndcX > 1f || ndcY < -1f || ndcY > 1f) {
                    continue;
                }
                int x = Math.round((ndcX * 0.5f + 0.5f) * width);
                int y = Math.round((1f - (ndcY * 0.5f + 0.5f)) * height);
                // Иконка примерно с видимую грань блока: её экранный размер ~ высота_экрана / (2·d·tg(fov/2)).
                // Вблизи — до 8× (блок в паре шагов крупный), вдали — не мельче 0,5×.
                double distance = Math.max(0.5, rel.length());
                double fov = Math.toRadians(mc.options.fov().get());
                double blockPixels = mc.getWindow().getGuiScaledHeight() / (2.0 * distance * Math.tan(fov / 2.0));
                float scale = (float) Math.max(0.5, Math.min(8.0, blockPixels / 16.0 * 1.25));
                g.pose().pushPose();
                g.pose().translate(x, y, 0);
                g.pose().scale(scale, scale, 1f);
                g.renderItem(mark.stack(), -8, -8);
                g.pose().popPose();
            }
            // Сквозь стены: иконки — часть HUD, мировая глубина их не перекрывает.
            g.flush();
        } finally {
            com.mojang.blaze3d.systems.RenderSystem.enableDepthTest();
        }
    }

    private OreHighlightOverlay() {}
}
