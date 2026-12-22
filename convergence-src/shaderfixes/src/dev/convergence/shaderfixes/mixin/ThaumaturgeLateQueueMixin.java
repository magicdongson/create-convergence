package dev.convergence.shaderfixes.mixin;

import com.leclowndu93150.thaumaturge.client.effect.LateWorldRenderQueue;
import com.leclowndu93150.thaumaturge.compat.iris.IrisCompat;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * With a shader pack on, Thaumaturge queues its eldritch portal surface (the obelisk's starfield) and draws it after the
 * whole level into Minecraft's main framebuffer. That framebuffer's depth does not hold the shader pack's terrain, so the
 * starfield showed through leaves and blocks. Instead, write the same quads into the block-entity buffer as an end-portal
 * surface: shader packs know that render type and depth-test it in their own pass.
 */
@Mixin(value = LateWorldRenderQueue.class, remap = false)
public abstract class ThaumaturgeLateQueueMixin {
    @Inject(method = "drawOwnShader", at = @At("HEAD"), cancellable = true, remap = false)
    private static void shaderfixes$portalThroughPipeline(PoseStack pose, MultiBufferSource buffers, RenderType type,
                                                         LateWorldRenderQueue.OwnShaderGeometry geometry, CallbackInfo ci) {
        if (!IrisCompat.shadersActive() || !type.toString().contains("tt_eldritch_portal_surface")) return;
        if (!IrisCompat.isShadowPass()) geometry.write(pose.last(), buffers.getBuffer(RenderType.endPortal()));
        ci.cancel();
    }
}
