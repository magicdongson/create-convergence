package dev.convergence.shaderfixes.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * AstemirLib (explosions and effects of Archie's Dinosaurs) copies the depth of the scene into a picture of the same format, and remembers the format by the number
 * of the framebuffer. Immersive Engineering and others add a stencil to that framebuffer later, with the same number: the formats differ, AMD and Mesa drivers refuse
 * the copy (OpenGL error 0x502 at blitDepth), and the effects are drawn without a scene. NVIDIA lets it pass. So the format is asked anew each time.
 */
@Pseudo
@Mixin(targets = "com.astemir.astemirlib.re.client.shader.post.PostProcessEngine", remap = false)
abstract class AstemirDepthFormatMixin {
    @Shadow private int cachedWorldDepthFbo;
    @Shadow private int cachedGuiDepthFbo;

    @Inject(method = {"resolveWorldDepthFormat", "resolveGuiDepthFormat"}, at = @At("HEAD"))
    private void convergence$askAnew(int fbo, CallbackInfoReturnable<Integer> cir) { cachedWorldDepthFbo = -1; cachedGuiDepthFbo = -1; }
}
