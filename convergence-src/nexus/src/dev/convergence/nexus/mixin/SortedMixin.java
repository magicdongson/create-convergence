package dev.convergence.nexus.mixin;

import dev.convergence.nexus.compat.SortedCompat;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Sorted's "store nearby" and "take from nearby", whether by key or button, go on to the vaults it cannot open. */
@Pseudo
@Mixin(targets = "com.sorted.client.SortedClient", remap = false)
abstract class SortedMixin {
    @Inject(method = "startNearbyQuickStack(I)V", at = @At("RETURN"), require = 0, remap = false)
    private static void nexus$store(int mode, CallbackInfo ci) { SortedCompat.vaultsNext(mode == 2 ? 1 : 0); }

    @Inject(method = "startNearbyQuickFill(I)V", at = @At("RETURN"), require = 0, remap = false)
    private static void nexus$take(int mode, CallbackInfo ci) { SortedCompat.vaultsNext(2); }
}
