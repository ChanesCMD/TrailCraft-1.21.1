package io.github.ChanesCMD.trailcraft.mixin;

import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.suggestion.Suggestion;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import io.github.ChanesCMD.trailcraft.TrailCraft;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.arguments.ResourceOrTagArgument;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Objects;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

/**
 * В мире TrailCraft /locate biome предлагает только биомы, которые реально есть в этом мире
 * (possibleBiomes источника биомов), а не весь реестр вместе с ванильными.
 */
@Mixin(ResourceOrTagArgument.class)
public abstract class ResourceOrTagArgumentMixin {
    @Shadow
    @Final
    private ResourceKey<? extends Registry<?>> registryKey;

    @Inject(method = "listSuggestions", at = @At("RETURN"))
    private <S> void trailcraft$onlyWorldBiomes(CommandContext<S> context, SuggestionsBuilder builder,
                                                CallbackInfoReturnable<CompletableFuture<Suggestions>> cir) {
        if (!(context.getSource() instanceof CommandSourceStack source)
                || !Registries.BIOME.equals(this.registryKey)) {
            return;
        }
        ServerLevel level = source.getServer().overworld();
        if (level == null) {
            return;
        }
        Set<ResourceLocation> possible = level.getChunkSource().getGenerator().getBiomeSource()
                .possibleBiomes().stream()
                .map(holder -> holder.unwrapKey().orElse(null))
                .filter(Objects::nonNull)
                .map(ResourceKey::location)
                .collect(Collectors.toSet());
        if (possible.stream().noneMatch(id -> TrailCraft.MODID.equals(id.getNamespace()))) {
            return;
        }
        // В пресете TrailCraft из ванильных биомов есть только эти пещеры; всё остальное — свои.
        Set<ResourceLocation> allowed = possible.stream()
                .filter(id -> id.getNamespace().equals(TrailCraft.MODID)
                        || id.equals(ResourceLocation.withDefaultNamespace("dripstone_caves"))
                        || id.equals(ResourceLocation.withDefaultNamespace("lush_caves")))
                .collect(Collectors.toSet());
        CompletableFuture<Suggestions> original = cir.getReturnValue();
        if (original == null) {
            return;
        }
        cir.setReturnValue(original.thenApply(suggestions -> {
            SuggestionsBuilder filtered = new SuggestionsBuilder(builder.getInput(),
                    suggestions.getRange().getStart());
            for (Suggestion suggestion : suggestions.getList()) {
                String text = suggestion.getText();
                if (text.startsWith("#")) {
                    continue;
                }
                ResourceLocation id = ResourceLocation.tryParse(text);
                if (id != null && allowed.contains(id)) {
                    filtered.suggest(text);
                }
            }
            return filtered.build();
        }));
    }
}
