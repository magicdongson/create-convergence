package dev.convergence.title.mixin;

import dev.convergence.title.TitleArt;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.SplashRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(SplashRenderer.class)
abstract class SplashMixin {
    @Inject(method = "render", at = @At("HEAD"), cancellable = true)
    private void convergence$splash(GuiGraphics g, int width, Font f, int color, CallbackInfo ci) { TitleArt.splash(g, width, color); ci.cancel(); }
}
