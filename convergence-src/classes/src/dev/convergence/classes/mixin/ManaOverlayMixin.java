package dev.convergence.classes.mixin;

import net.mcreator.throwback.client.screens.ManaBarOverlay;
import net.mcreator.throwback.client.screens.ManacounterOverlay;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Throwback's bar and its number in the corner. Iron's bar shows the one mana there is. */
@Mixin({ManaBarOverlay.class, ManacounterOverlay.class})
abstract class ManaOverlayMixin {
    @Inject(method = "eventHandler", at = @At("HEAD"), cancellable = true)
    private static void classes$noSecondBar(CallbackInfo ci) { ci.cancel(); }
}
