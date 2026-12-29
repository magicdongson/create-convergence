package dev.convergence.shaderfixes.mixin;

import dev.convergence.shaderfixes.GlCopies;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** Iris keeps the depth from before water and before the hand; see {@link GlCopies}. */
@Mixin(targets = "net.irisshaders.iris.gl.texture.DepthCopyStrategy$Gl43CopyImage", remap = false)
abstract class CopyIrisDepthMixin {
    @Redirect(method = "copy", at = @At(value = "INVOKE", target = "Lorg/lwjgl/opengl/GL43C;glCopyImageSubData(IIIIIIIIIIIIIII)V"))
    private void shaderfixes$copy(int from, int t, int level, int x, int y, int z, int to, int t2, int level2, int x2, int y2, int z2, int w, int h, int d) {
        GlCopies.copy(from, level, x, y, to, level2, x2, y2, w, h);
    }
}
