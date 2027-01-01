// SPDX-License-Identifier: GPL-3.0-only
package dev.convergence.worldrules.mixin;

import dev.convergence.worldrules.SeedPrint;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** See {@link SeedPrint}. Not in SeedSharing itself: a server that has to transform that class looks for the game's client and stops when a player leaves. */
@Pseudo
@Mixin(targets = "mobius.voxyseedgen.net.SeedShare$ClientMods", remap = false)
public abstract class SeedPrintMixin {
    @Inject(method = "worldgen", at = @At("RETURN"), cancellable = true, remap = false)
    private void worldrules$sameShape(CallbackInfoReturnable<String> cir) { cir.setReturnValue(SeedPrint.of(cir.getReturnValue())); }
}
