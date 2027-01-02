// SPDX-License-Identifier: GPL-3.0-only
package dev.convergence.shaderfixes.mixin;

import dev.convergence.shaderfixes.FarAir;
import me.cortex.voxy.common.voxelization.VoxelizedSection;
import me.cortex.voxy.common.world.WorldEngine;
import me.cortex.voxy.common.world.WorldUpdater;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** See {@link FarAir#up}. */
@Mixin(value = WorldUpdater.class, remap = false)
abstract class VoxyAirMixin {
    @Inject(method = "insertUpdate", at = @At("TAIL"), remap = false)
    private static void shaderfixes$up(WorldEngine e, VoxelizedSection s, CallbackInfo ci) { FarAir.up(e, s); }
}
