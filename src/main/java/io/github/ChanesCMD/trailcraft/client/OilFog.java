package io.github.ChanesCMD.trailcraft.client;

import io.github.ChanesCMD.trailcraft.TrailCraft;
import io.github.ChanesCMD.trailcraft.init.ModFluids;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.material.FluidState;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ViewportEvent;
import net.minecraft.client.renderer.FogRenderer;

/** Туман под нефтью: густой, почти чёрный, немного дальше лавового. */
@EventBusSubscriber(modid = TrailCraft.MODID, value = Dist.CLIENT)
public final class OilFog {
    private static final float FOG_START = 0.5F;
    private static final float FOG_END = 2.5F;

    @SubscribeEvent
    public static void onRenderFog(ViewportEvent.RenderFog event) {
        if (event.getMode() != FogRenderer.FogMode.FOG_TERRAIN || !inOil()) {
            return;
        }
        event.setNearPlaneDistance(FOG_START);
        event.setFarPlaneDistance(FOG_END);
        event.setCanceled(true);
    }

    @SubscribeEvent
    public static void onFogColor(ViewportEvent.ComputeFogColor event) {
        if (!inOil()) {
            return;
        }
        event.setRed(0.015F);
        event.setGreen(0.013F);
        event.setBlue(0.011F);
    }

    private static boolean inOil() {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.level == null || minecraft.gameRenderer == null) {
            return false;
        }
        Camera camera = minecraft.gameRenderer.getMainCamera();
        BlockPos pos = BlockPos.containing(camera.getPosition());
        FluidState fluid = minecraft.level.getFluidState(pos);
        return fluid.getType().isSame(ModFluids.OIL.source.get())
                || fluid.getType().isSame(ModFluids.OIL.flowing.get());
    }

    private OilFog() {}
}
