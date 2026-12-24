package dev.convergence.title.mixin;

import dev.convergence.title.TitleArt;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.LogoRenderer;
import net.minecraft.client.gui.screens.TitleScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LogoRenderer.class)
abstract class LogoMixin {
    @Inject(method = "renderLogo(Lnet/minecraft/client/gui/GuiGraphics;IFI)V", at = @At("HEAD"), cancellable = true)
    private void convergence$logo(GuiGraphics g, int width, float alpha, int y, CallbackInfo ci) {
        if (Minecraft.getInstance().screen instanceof TitleScreen) { TitleArt.logo(g, width, alpha); ci.cancel(); }   // the credits keep Minecraft's logo
    }
}
