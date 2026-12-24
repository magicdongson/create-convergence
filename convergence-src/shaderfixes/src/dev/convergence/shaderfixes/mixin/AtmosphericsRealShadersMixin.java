package dev.convergence.shaderfixes.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** With a pack the mod swaps its comet, rays, pillars and pearl clouds for striped stand-ins, because Iris would hide the real ones.
 *  {@link dev.convergence.shaderfixes.LateDraws} shows the real ones, so it need not. */
@Mixin(targets = "com.enzonic.aeronauticswinds.client.RareEventShaders", remap = false)
public abstract class AtmosphericsRealShadersMixin {
    @Redirect(method = "available", at = @At(value = "INVOKE", target = "Lcom/enzonic/aeronauticswinds/client/IrisCloudCompat;isShaderPackInUse()Z"), remap = false)
    private static boolean shaderfixes$shownLate() { return false; }
}
