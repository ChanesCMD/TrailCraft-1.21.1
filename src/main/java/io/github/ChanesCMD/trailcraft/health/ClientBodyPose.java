package io.github.ChanesCMD.trailcraft.health;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.Pose;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import io.github.ChanesCMD.trailcraft.TrailCraft;

/** Клиентская страховка: обе ноги без HP — принудительно ложимся (сервер тоже форсирует позу). */
@EventBusSubscriber(modid = TrailCraft.MODID, value = Dist.CLIENT)
public final class ClientBodyPose {
    @SubscribeEvent
    public static void onTick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof LocalPlayer player)) {
            return;
        }
        if (Minecraft.getInstance().player != player) {
            return;
        }
        boolean both = BodyHealth.fraction(player, BodyHealth.Part.LEFT_LEG) <= 0f
                && BodyHealth.fraction(player, BodyHealth.Part.RIGHT_LEG) <= 0f;
        if (both) {
            player.setForcedPose(Pose.SWIMMING);
            player.setPose(Pose.SWIMMING);
        } else {
            player.setForcedPose(null);
        }
    }

    private ClientBodyPose() {}
}
