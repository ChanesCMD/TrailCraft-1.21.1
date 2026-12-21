package io.github.ChanesCMD.trailcraft.mixin;

import io.github.ChanesCMD.trailcraft.init.ModComponents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.ItemInHandRenderer;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Обновление температуры (trailcraft:heat) и прочности (minecraft:damage) не должно запускать
 * анимацию «достал предмет заново» и дёргать предмет в руке. Остальные изменения стака
 * (другой предмет, количество, содержимое, cast и т. п.) анимацию по-прежнему запускают.
 */
@Mixin(ItemInHandRenderer.class)
public abstract class ItemInHandRendererMixin {
    @Shadow
    private ItemStack mainHandItem;
    @Shadow
    private ItemStack offHandItem;

    @Inject(method = "tick", at = @At("HEAD"))
    private void trailcraft$keepHandOnHeatOrDamage(CallbackInfo ci) {
        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null) {
            return;
        }
        ItemStack main = player.getMainHandItem();
        ItemStack off = player.getOffhandItem();
        if (sameExceptHeatAndDamage(this.mainHandItem, main)) {
            this.mainHandItem = main;
        }
        if (sameExceptHeatAndDamage(this.offHandItem, off)) {
            this.offHandItem = off;
        }
    }

    @Unique
    private static boolean sameExceptHeatAndDamage(ItemStack oldStack, ItemStack newStack) {
        if (oldStack == newStack) {
            return true;
        }
        if (oldStack.isEmpty() && newStack.isEmpty()) {
            return true;
        }
        if (oldStack.isEmpty() || newStack.isEmpty()) {
            return false;
        }
        ItemStack oldCopy = oldStack.copy();
        ItemStack newCopy = newStack.copy();
        oldCopy.remove(ModComponents.HEAT.get());
        newCopy.remove(ModComponents.HEAT.get());
        oldCopy.remove(DataComponents.DAMAGE);
        newCopy.remove(DataComponents.DAMAGE);
        return ItemStack.matches(oldCopy, newCopy);
    }
}
