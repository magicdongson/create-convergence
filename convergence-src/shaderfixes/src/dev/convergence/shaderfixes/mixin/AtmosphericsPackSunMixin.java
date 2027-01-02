// SPDX-License-Identifier: GPL-3.0-only
package dev.convergence.shaderfixes.mixin;

import dev.convergence.shaderfixes.SunPicture;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Eclipse's own round sun, see {@link SunPicture#eclipsePack}. */
@Mixin(targets = "com.enzonic.aeronauticswinds.client.ShaderPackSun", remap = false)
public abstract class AtmosphericsPackSunMixin {
    @Inject(method = "roundDegrees", at = @At("RETURN"), cancellable = true, remap = false)
    private static void shaderfixes$eclipse(CallbackInfoReturnable<Double> cir) { if (cir.getReturnValueD() <= 0) { double d = SunPicture.eclipsePack(); if (d > 0) cir.setReturnValue(d); } }
}
