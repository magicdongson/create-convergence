package dev.convergence.packpolish.mixin.augmented;

import com.ashrex.augmented.event.FeedingEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Gutquench picks its food itself now (MoreAugments): this one ate rotten flesh and golden apples and lost the bowls. */
@Mixin(value = FeedingEvent.class, remap = false)
abstract class FeedingEventMixin {
    @Inject(method = "hungry", at = @At("HEAD"), cancellable = true)
    private static void packpolish$quiet(net.neoforged.neoforge.event.tick.PlayerTickEvent.Pre event, CallbackInfo ci) { ci.cancel(); }
}
