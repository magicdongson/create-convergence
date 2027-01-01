package dev.convergence.packpolish.mixin.augmented;

import com.ashrex.augmented.event.ExperienceEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** This augment keeps mana now (Wellspring). The grave keeps the experience, so it came back twice. */
@Mixin(value = ExperienceEvent.class, remap = false)
abstract class ExperienceEventMixin {
    @Inject(method = "storeXP", at = @At("HEAD"), cancellable = true)
    private static void packpolish$quiet(net.neoforged.neoforge.event.tick.PlayerTickEvent.Pre event, CallbackInfo ci) { ci.cancel(); }
}
