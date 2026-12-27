package dev.convergence.worldrules.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

/** Legendary Survival cools whoever is in the shade or in the rain on a hot day, but asks for the time since the world began:
 *  after the first noon that was never true again. It gets the time of the day, as its other modifiers do. */
@Pseudo
@Mixin(targets = "sfiomn.legendarysurvivaloverhaul.common.temperature.WeatherModifier", remap = false)
public abstract class ShadeMixin {
    @ModifyExpressionValue(method = "getWorldInfluence", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/storage/LevelData;getDayTime()J"))
    private long worldrules$today(long time) { return Math.floorMod(time, 24000L); }
}
