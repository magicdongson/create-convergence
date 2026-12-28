package dev.convergence.shaderfixes.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Living Horizons paints lighter and darker patches on grass and leaves, by position. Voxy asks for the colour of a block only once for
 * each biome, at 0 0 0, and gives it to all far terrain. The patch at 0 0 is the darkest there is for grass and nearly the lightest for
 * leaves, so far grass was too dark and far leaves too yellow, with a line where the near terrain ends. That one spot is now plain.
 */
@Pseudo
@Mixin(targets = "dev.thekryzzz.livinghorizons.client.GroundTint", remap = false)
public abstract class HorizonsFarTintMixin {
    @Inject(method = {"grass", "foliage"}, at = @At("HEAD"), cancellable = true)
    private static void convergence$plainForVoxy(int rgb, int x, int z, CallbackInfoReturnable<Integer> cir) {
        if (x == 0 && z == 0) cir.setReturnValue(rgb);
    }
}
