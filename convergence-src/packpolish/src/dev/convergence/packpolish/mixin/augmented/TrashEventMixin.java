package dev.convergence.packpolish.mixin.augmented;

import com.ashrex.augmented.event.TrashEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Cinderbin burns what this threw on the ground. */
@Mixin(value = TrashEvent.class, remap = false)
abstract class TrashEventMixin {
    @Inject(method = "trash", at = @At("HEAD"), cancellable = true)
    private static void packpolish$quiet(net.neoforged.neoforge.event.tick.PlayerTickEvent.Pre event, CallbackInfo ci) { ci.cancel(); }
}
