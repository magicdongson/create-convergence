package dev.convergence.title.mixin;

import dev.convergence.title.ScreenPanorama;
import dev.convergence.title.TitleArt;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.PanoramaRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Minecraft's own panorama, also behind the options and the world list. Mods with a panorama of their own, like Create, keep it. */
@Mixin(PanoramaRenderer.class)
abstract class PanoramaMixin {
    @Inject(method = "render", at = @At("HEAD"), cancellable = true)
    private void convergence$scene(GuiGraphics g, int w, int h, float fade, float pt, CallbackInfo ci) {
        if ((Object) this == ScreenPanorama.get()) { TitleArt.scene(g); ci.cancel(); }
    }
}
