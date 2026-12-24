package dev.convergence.shaderfixes.mixin;

import dev.convergence.shaderfixes.PackEclipse;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Our pack draws the eclipse, see {@link PackEclipse}: the mod's own moon, corona and sun picture stay away then. */
@Mixin(targets = "com.enzonic.aeronauticswinds.client.SpectacleRenderer", remap = false)
public abstract class AtmosphericsEclipseMixin {
    @Inject(method = "phase", at = @At("RETURN"), remap = false)
    private static void shaderfixes$phase(CallbackInfoReturnable<Double> cir) { PackEclipse.phase = cir.getReturnValueD(); }

    @Inject(method = {"packMoon", "eclipseLayer", "corona"}, at = @At("HEAD"), cancellable = true, remap = false)
    private static void shaderfixes$byThePack(CallbackInfo ci) { if (PackEclipse.drawn()) ci.cancel(); }

    @Inject(method = "packRoundSun", at = @At("HEAD"), cancellable = true, remap = false)
    private static void shaderfixes$packsSun(CallbackInfoReturnable<Boolean> cir) { if (PackEclipse.drawn()) cir.setReturnValue(false); }
}
