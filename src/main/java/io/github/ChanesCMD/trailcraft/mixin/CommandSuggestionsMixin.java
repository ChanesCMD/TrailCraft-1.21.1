package io.github.ChanesCMD.trailcraft.mixin;

import com.mojang.brigadier.suggestion.Suggestion;
import com.mojang.brigadier.suggestion.Suggestions;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.protocol.game.ClientboundCommandSuggestionsPacket;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import java.util.List;

/**
 * Клиентская страховка для /locate biome: даже если сервер прислал ванильные биомы,
 * в подсказках остаются только биомы TrailCraft и два пещерных ванильных биома.
 */
@Mixin(ClientPacketListener.class)
public abstract class CommandSuggestionsMixin {
    @Redirect(method = "handleCommandSuggestions",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/network/protocol/game/ClientboundCommandSuggestionsPacket;toSuggestions()Lcom/mojang/brigadier/suggestion/Suggestions;"))
    private Suggestions trailcraft$filterBiomeSuggestions(ClientboundCommandSuggestionsPacket packet) {
        Suggestions original = packet.toSuggestions();
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.level == null) {
            return original;
        }
        List<Suggestion> list = original.getList();
        Registry<?> biomes = minecraft.level.registryAccess().registryOrThrow(Registries.BIOME);
        List<Suggestion> kept = list.stream().filter(suggestion -> {
            ResourceLocation id = ResourceLocation.tryParse(suggestion.getText());
            if (id == null || !id.getNamespace().equals("minecraft") || !biomes.containsKey(id)) {
                return true;
            }
            return id.getPath().equals("dripstone_caves") || id.getPath().equals("lush_caves");
        }).toList();
        return new Suggestions(original.getRange(), kept);
    }
}
