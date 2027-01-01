package dev.convergence.shaderfixes.mixin;

import dev.convergence.shaderfixes.FarClouds;
import me.cortex.voxy.client.config.VoxyConfig;
import me.cortex.voxy.client.core.AbstractRenderPipeline;
import me.cortex.voxy.client.core.VoxyRenderSystem;
import me.cortex.voxy.client.core.rendering.Viewport;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Tells {@link FarClouds} where Voxy's land lies in this frame. Its largest pieces are 512 blocks wide, and the distance counts those. */
@Mixin(value = VoxyRenderSystem.class, remap = false)
abstract class VoxyFarCloudsMixin {
    @Shadow(remap = false) @Final private AbstractRenderPipeline pipeline;
    @Inject(method = "renderOpaque", at = @At("RETURN"), remap = false)
    private void shaderfixes$clouds(Viewport<?> v, CallbackInfo ci) {
        if (v == null || v.width <= 0 || pipeline.fb.getDepthTex() == null) return;
        FarClouds.land(pipeline.fb.getDepthTex().id, v.MVP, v.vanillaProjection, v.modelView, v.cameraX, v.cameraY, v.cameraZ, VoxyConfig.CONFIG.sectionRenderDistance * 512);
    }
}
