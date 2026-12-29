package dev.convergence.shaderfixes.mixin;

import com.mojang.blaze3d.platform.GlStateManager;
import dev.convergence.shaderfixes.GlCopies;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** The number of a deleted texture is given out again, maybe with another format. */
@Mixin(value = GlStateManager.class, remap = false)
abstract class CopyForgetMixin {
    @Inject(method = {"_deleteTexture", "_deleteTextures"}, at = @At("HEAD"))
    private static void shaderfixes$forget(CallbackInfo ci) { GlCopies.forget(); }
}
