package dev.convergence.packpolish.mixin.obscure_tooltips;

import dev.convergence.packpolish.Tooltips;
import dev.obscuria.tooltips.client.TooltipRenderer;
import dev.obscuria.tooltips.client.TooltipState;
import dev.obscuria.tooltips.client.tooltip.layout.TooltipLayout;
import java.util.List;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** It leaves tooltips without an item to vanilla. They get the same panel, frame, wrapping and scrolling, only no header. */
@Mixin(value = TooltipRenderer.class, remap = false)
abstract class TooltipRendererMixin {
    @Shadow private static ItemStack actualStack;
    @Shadow private static TooltipLayout<?> layout;
    @Shadow private static TooltipState state;

    @Inject(method = "perform", at = @At("RETURN"), cancellable = true)
    private static void packpolish$plain(List<ClientTooltipComponent> lines, CallbackInfoReturnable<Boolean> cir) {
        if (cir.getReturnValue()) return;
        actualStack = ItemStack.EMPTY;
        layout = Tooltips.PLAIN;
        state = Tooltips.plain(lines);
        cir.setReturnValue(true);
    }
}
