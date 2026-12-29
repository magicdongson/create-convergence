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
        // the enlarged depth is coarser than the screen: without this the pane itself would hide its film in stripes
        RenderSystem.polygonOffset(-3, -3);
        RenderSystem.enablePolygonOffset();
    }

    @Inject(method = "fog", at = @At("RETURN"))
    private static void shaderfixes$done(CallbackInfo ci) {
        RenderSystem.polygonOffset(0, 0);
        RenderSystem.disablePolygonOffset();
    }
}
