package dev.convergence.packpolish.mixin.iris;

import dev.convergence.packpolish.OreGlow;
import dev.convergence.packpolish.OreMips;
import net.irisshaders.iris.pbr.mipmap.CustomMipmapGenerator;
import net.minecraft.client.renderer.texture.SpriteContents;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** The smaller pictures of our ore masks keep their light. Masks of other packs stay as Iris makes them. */
@Mixin(targets = "net.irisshaders.iris.pbr.loader.AtlasPBRLoader$PBRSpriteContents")
public abstract class PbrSpriteMixin {
    @Inject(method = "getMipmapGenerator", at = @At("HEAD"), cancellable = true)
    private void convergence$keepLight(CallbackInfoReturnable<CustomMipmapGenerator> cir) {
        if (OreGlow.isMask(((SpriteContents) (Object) this).name())) cir.setReturnValue(OreMips::mask);
    }
}
