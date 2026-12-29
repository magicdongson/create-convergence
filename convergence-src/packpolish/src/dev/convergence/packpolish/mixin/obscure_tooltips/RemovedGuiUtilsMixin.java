package dev.convergence.packpolish.mixin.obscure_tooltips;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.simibubi.create.foundation.gui.RemovedGuiUtils;
import dev.convergence.packpolish.Tooltips;
import net.minecraft.client.gui.GuiGraphics;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** The box of the Engineer's Goggles is nine gradients: the middle one becomes our panel and frame, the edges go. */
@Mixin(value = RemovedGuiUtils.class, remap = false)
abstract class RemovedGuiUtilsMixin {
    @WrapOperation(method = "drawHoveringText(Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/client/gui/GuiGraphics;Ljava/util/List;IIIIIIIILnet/minecraft/client/gui/Font;)V",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiGraphics;fillGradient(IIIIIII)V"))
    private static void packpolish$box(GuiGraphics g, int x1, int y1, int x2, int y2, int z, int from, int to, Operation<Void> original) {
        if (!Tooltips.on()) original.call(g, x1, y1, x2, y2, z, from, to);
        // the box fades in: its colour comes with less alpha than the 240 of a full one, or the 180 of Create's own theme
        else if (x2 - x1 > 1 && y2 - y1 > 1) Tooltips.box(g, x1 + 3, y1 + 3, x2 - x1 - 6, y2 - y1 - 6, z, Math.min(1, (from >>> 24) / 160F));
    }
}
