package dev.convergence.shaderfixes.mixin;

import com.duffopuffo.weatherglass.client.FogBlurRenderer;
import com.mojang.blaze3d.systems.RenderSystem;
import dev.convergence.shaderfixes.LateDepth;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Weather Glass draws fogged and frosted windows after the shader pack, by the depth the pack left behind. That one is shrunken
 *  (see {@link LateDepth}), so windows showed through the roof above them. */
@Mixin(value = FogBlurRenderer.class, remap = false)
abstract class WeatherGlassFogMixin {
    @Inject(method = "fog", at = @At("HEAD"))
    private static void shaderfixes$realDepth(CallbackInfo ci) {
        if (!LateDepth.ready()) return;
        // the film lies 3 to 5 thousandths of a block before its pane, less than the enlarged depth can tell apart: move it forward,
        // or the pane hides its own film in stripes that change every frame
        RenderSystem.polygonOffset(-3, -500);
        RenderSystem.enablePolygonOffset();
    }

    @Inject(method = "fog", at = @At("RETURN"))
    private static void shaderfixes$done(CallbackInfo ci) {
        RenderSystem.polygonOffset(0, 0);
        RenderSystem.disablePolygonOffset();
    }
}
