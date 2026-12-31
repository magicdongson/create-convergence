package dev.convergence.shaderfixes.mixin;

import dev.convergence.shaderfixes.Settings;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Living Horizons has the same ice in the air over sunny snow, in one setting with its flurries and drifting snow, which stay. */
@Pseudo
@Mixin(targets = "dev.thekryzzz.livinghorizons.client.life.AmbientLife", remap = false)
abstract class HorizonsHangingIceMixin {
    @Inject(method = "sampleSparkle", at = @At("HEAD"), cancellable = true)
    private static void shaderfixes$ice(CallbackInfo ci) { if (!Settings.ice()) ci.cancel(); }
}
