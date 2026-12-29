package dev.convergence.shaderfixes.mixin;

import dev.convergence.shaderfixes.GlCopies;
import dev.convergence.shaderfixes.LateDepth;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Voxel Sprout (inside Sorted) copies the shader pack's depth for its outlines. It attached only the depth half of a texture that
 *  holds depth and stencil together, so each copy failed: an error in the log every frame, and outlines tested by the wrong depth. */
@Mixin(targets = "com.voxelsprout.common.render.WorldOverlay261", remap = false)
abstract class CopySproutDepthMixin {
    /** A pack that draws small has a shrunken depth. Then the enlarged one in the main picture is the right one, and stays. */
    @Inject(method = "copyIrisDepthToMain", at = @At("HEAD"), cancellable = true)
    private static void shaderfixes$enlarged(CallbackInfo ci) {
        if (LateDepth.ready()) ci.cancel();
    }

    @ModifyArg(method = "copyIrisDepthToMain", index = 1, at = @At(value = "INVOKE", target = "Lorg/lwjgl/opengl/GL30;glFramebufferTexture2D(IIIII)V"))
    private static int shaderfixes$bothHalves(int target, int attachment, int kind, int texture, int level) {
        return GlCopies.stencil(GlCopies.format(texture)) ? 0x821A : attachment;
    }
}
