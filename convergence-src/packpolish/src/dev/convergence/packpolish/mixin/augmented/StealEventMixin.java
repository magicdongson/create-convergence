package dev.convergence.packpolish.mixin.augmented;

import com.ashrex.augmented.event.StealEvent;
import net.neoforged.neoforge.event.entity.player.PlayerContainerEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** This augment drinks now (Waterskin); the alarm is gone. */
@Mixin(value = StealEvent.class, remap = false)
abstract class StealEventMixin {
    @Inject(method = "steal", at = @At("HEAD"), cancellable = true)
    private static void packpolish$quiet(PlayerContainerEvent.Open event, CallbackInfo ci) { ci.cancel(); }
}
