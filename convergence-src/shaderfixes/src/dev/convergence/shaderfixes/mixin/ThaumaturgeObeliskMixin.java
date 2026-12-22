package dev.convergence.shaderfixes.mixin;

import com.leclowndu93150.thaumaturge.client.effect.LateWorldRenderQueue;
import com.leclowndu93150.thaumaturge.client.render.blockentity.EldritchObeliskRenderer;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * The Eldritch Obelisk is a 3-high frame (obelisk_side.png, transparent in the middle) around an end-portal-style
 * starfield drawn by its own shader. Shader packs draw that starfield with holes and smears, or not at all from some
 * angles, which left a see-through glass outline. The Convergence Fixes resource pack paints the sides opaque (dark
 * obsidian with a starry inlay), so the obelisk no longer draws the starfield behind them. The Eldritch Portal block
 * still draws its own surface; only the obelisk's call is skipped.
 */
@Mixin(value = EldritchObeliskRenderer.class, remap = false)
public abstract class ThaumaturgeObeliskMixin {
    @Redirect(method = "render(Lcom/leclowndu93150/thaumaturge/content/eldritch/block/BlockEntityEldritchObelisk;FLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;II)V",
              at = @At(value = "INVOKE",
                       target = "Lcom/leclowndu93150/thaumaturge/client/render/blockentity/EldritchPortalSurface;draw(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;Lcom/leclowndu93150/thaumaturge/client/effect/LateWorldRenderQueue$OwnShaderGeometry;)V"),
              remap = false)
    private void shaderfixes$solidObelisk(PoseStack pose, MultiBufferSource buffers, LateWorldRenderQueue.OwnShaderGeometry geometry) {
        // no starfield: the opaque side texture is the obelisk's face now
    }
}
