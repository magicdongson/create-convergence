// SPDX-License-Identifier: GPL-3.0-only
package dev.convergence.shaderfixes.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Voxy SeedGen tells the player in red, in every world, to uninstall Voxy World Gen. Here the two share the work: Voxy World Gen makes the real land close by, which the map shows and a server sends,
 *  and SeedGen draws only what lies beyond it (its own real chunks are off, and it skips what is there already). */
@Mixin(targets = "mobius.voxyseedgen.config.VoxyWorldgen", remap = false)
public abstract class SeedGenNoticeMixin {
    @Inject(method = "entered", at = @At("HEAD"), cancellable = true, remap = false)
    private static void shaderfixes$both(CallbackInfo ci) { if (!shaderfixes$real()) ci.cancel(); }

    /** Should a player switch its real chunks on, then both make the same land, and the notice is right. */
    private static boolean shaderfixes$real() {
        try {
            Class<?> c = Class.forName("mobius.voxyseedgen.config.VoxySeedGenConfig");
            return c.getField("realChunks").getBoolean(c.getMethod("get").invoke(null));
        } catch (ReflectiveOperationException e) { return false; }
    }
}
