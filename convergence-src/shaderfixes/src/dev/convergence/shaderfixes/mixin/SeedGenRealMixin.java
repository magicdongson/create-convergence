// SPDX-License-Identifier: GPL-3.0-only
package dev.convergence.shaderfixes.mixin;

import dev.convergence.shaderfixes.FarAir;
import me.cortex.voxy.common.world.WorldEngine;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Voxy SeedGen looks once, before it starts on 64 chunks, which of them are there already. The real one may have come since. */
@Mixin(targets = {"mobius.voxyseedgen.voxy.VoxyChunkWriter", "mobius.voxyseedgen.voxy.LadderWriter"}, remap = false)
abstract class SeedGenRealMixin {
    @Shadow(remap = false) @Final private WorldEngine engine;
    @Inject(method = "wantsChunk", at = @At("HEAD"), cancellable = true, remap = false)
    private void shaderfixes$real(int x, int z, CallbackInfoReturnable<Boolean> ci) { if (FarAir.real(engine, x, z)) ci.setReturnValue(false); }
}
