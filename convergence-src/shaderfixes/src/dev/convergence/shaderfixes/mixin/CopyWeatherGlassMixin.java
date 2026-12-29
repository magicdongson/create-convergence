package dev.convergence.shaderfixes.mixin;

import dev.convergence.shaderfixes.GlCopies;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** Weather Glass copies its film into the block atlas, which Minecraft makes without an exact format; see {@link GlCopies}. */
@Mixin(targets = "com.duffopuffo.weatherglass.client.SpriteUpload", remap = false)
abstract class CopyWeatherGlassMixin {
    @Redirect(method = "flush", at = @At(value = "INVOKE", target = "Lorg/lwjgl/opengl/GL43;glCopyImageSubData(IIIIIIIIIIIIIII)V"))
    private void shaderfixes$copy(int from, int t, int level, int x, int y, int z, int to, int t2, int level2, int x2, int y2, int z2, int w, int h, int d) {
        GlCopies.copy(from, level, x, y, to, level2, x2, y2, w, h);
    }
}
