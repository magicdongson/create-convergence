package dev.convergence.builderlinks.mixin;

import dev.convergence.builderlinks.KeepsPass;
import net.caffeinemc.mods.sodium.client.render.chunk.compile.pipeline.BlockRenderer;
import net.caffeinemc.mods.sodium.client.render.chunk.terrain.TerrainRenderPass;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Sodium moves clear glass out of the see-through layer. Iris stops that for the glass a shader pack names, but asks for the block, and that is a framed one. */
@Mixin(value = BlockRenderer.class, remap = false)
abstract class KeepPassMixin implements KeepsPass {
    @Unique private boolean links$keep;
    @Override public void links$keepPass(boolean keep) { links$keep = keep; }

    @Inject(method = "attemptPassDowngrade", at = @At("HEAD"), cancellable = true)
    private void links$stay(TextureAtlasSprite sprite, TerrainRenderPass pass, CallbackInfoReturnable<TerrainRenderPass> cir) { if (links$keep) cir.setReturnValue(null); }
}
