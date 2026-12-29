package dev.convergence.packpolish.mixin.obscure_tooltips;

import dev.convergence.packpolish.Tooltips;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.tooltip.TooltipRenderUtil;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Mods that place their hover boxes themselves (spell slots, framed blocks, Immersive Engineering) still ask here for the background. */
@Mixin(TooltipRenderUtil.class)
abstract class TooltipRenderUtilMixin {
    @Inject(method = "renderTooltipBackground(Lnet/minecraft/client/gui/GuiGraphics;IIIIIIIII)V", at = @At("HEAD"), cancellable = true)
    private static void packpolish$box(GuiGraphics g, int x, int y, int w, int h, int z, int top, int bottom, int borderTop, int borderBottom, CallbackInfo ci) {
        if (!Tooltips.on()) return;
        Tooltips.box(g, x, y, w, h, z, 1);
        ci.cancel();
    }
}
