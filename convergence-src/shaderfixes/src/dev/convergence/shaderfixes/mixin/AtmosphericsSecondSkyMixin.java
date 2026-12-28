package dev.convergence.shaderfixes.mixin;

import dev.convergence.shaderfixes.SecondSky;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** See SecondSky. */
@Pseudo
@Mixin(targets = "com.enzonic.aeronauticswinds.client.LayeredCloudRenderer", remap = false)
public abstract class AtmosphericsSecondSkyMixin {
    @Inject(method = "render", at = @At("HEAD"), cancellable = true)
    private static void convergence$notInSecondSky(CallbackInfo ci) { if (SecondSky.now) ci.cancel(); }
}
