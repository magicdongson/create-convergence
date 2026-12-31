package dev.convergence.classes.mixin;

import dev.convergence.classes.Claws;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Legendary Monsters' Bleeding never told the game that it wants a turn, so it did nothing. It gets one, with the pack's damage instead of its own (1 to 3 at every tick). */
@Mixin(targets = "net.miauczel.legendary_monsters.effect.custom.Bleeding")
abstract class BleedingMixin extends MobEffect {
    private BleedingMixin(MobEffectCategory category, int color) { super(category, color); }

    @Override public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) { return true; }

    @Inject(method = "applyEffectTick", at = @At("HEAD"), cancellable = true)
    private void classes$bleed(LivingEntity e, int amplifier, CallbackInfoReturnable<Boolean> cir) {
        Claws.bleed(e, amplifier);
        cir.setReturnValue(true);
    }
}
