package io.github.ChanesCMD.trailcraft.water;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;

/**
 * «Освежение»: глоток воды в жару (выше 28 °C) на две минуты снижает ощущаемую температуру на 5 °C.
 * Само снижение считает ClimateEvents; эффект — только срок и видимая иконка.
 */
public class RefreshmentEffect extends MobEffect {
    public RefreshmentEffect() {
        super(MobEffectCategory.BENEFICIAL, 0x8FE2FF);
    }
}
