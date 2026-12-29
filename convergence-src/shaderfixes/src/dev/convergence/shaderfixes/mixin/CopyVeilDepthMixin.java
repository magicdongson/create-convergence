package dev.convergence.shaderfixes.mixin;

import com.mojang.blaze3d.pipeline.MainTarget;
import com.mojang.blaze3d.pipeline.RenderTarget;
import dev.convergence.shaderfixes.GlCopies;
import org.lwjgl.opengl.GL;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Veil copies depth into the main picture without asking whether the formats fit; see {@link GlCopies}. Runs before Veil's own, for
 *  exactly the cases Veil would take. */
@Mixin(value = RenderTarget.class, priority = 500)
abstract class CopyVeilDepthMixin {
    @Inject(method = "copyDepthFrom", at = @At("HEAD"), cancellable = true)
    private void shaderfixes$copy(RenderTarget from, CallbackInfo ci) {
        RenderTarget me = (RenderTarget) (Object) this;
        if (!(me instanceof MainTarget) || !me.useDepth || !from.useDepth || me.width != from.width || me.height != from.height) return;
        if (GL.getCapabilities().glCopyImageSubData == 0) return;
        GlCopies.copy(from.getDepthTextureId(), 0, 0, 0, me.getDepthTextureId(), 0, 0, 0, me.width, me.height);
        ci.cancel();
    }
}
