package dev.convergence.shaderfixes.mixin;

import dev.convergence.shaderfixes.SecondSky;
import net.minecraft.client.DeltaTracker;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** See SecondSky. */
@Pseudo
@Mixin(targets = "com.hollingsworth.arsnouveau.client.SkyTextureHandler", remap = false)
public abstract class ArsSecondSkyMixin {
    @Inject(method = "renderSky", at = @At("HEAD"))
    private static void convergence$begin(CallbackInfo ci) { SecondSky.now = true; }

    @Inject(method = "renderSky", at = @At("RETURN"))
    private static void convergence$end(CallbackInfo ci) { SecondSky.now = false; }

    /** It took the length of the frame for the time within the tick, so sun and clouds were at another time than in the real sky. */
    @Redirect(method = "renderSky", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/DeltaTracker;getGameTimeDeltaTicks()F"))
    private static float convergence$partialTick(DeltaTracker time) { return time.getGameTimeDeltaPartialTick(false); }
}
