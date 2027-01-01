package dev.convergence.packpolish.mixin.augmented;

import com.ashrex.augmented.event.ToolSwapEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Switchup looks for the best tool now (MoreAugments): this one took the last pickaxe it found, also when it was too weak. */
@Mixin(value = ToolSwapEvent.class, remap = false)
abstract class ToolSwapEventMixin {
    @Inject(method = "startBreak", at = @At("HEAD"), cancellable = true)
    private static void packpolish$quiet(net.neoforged.neoforge.event.entity.player.PlayerInteractEvent.LeftClickBlock event, CallbackInfo ci) { ci.cancel(); }
}
