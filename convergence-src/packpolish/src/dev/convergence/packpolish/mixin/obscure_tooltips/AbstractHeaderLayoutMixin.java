package dev.convergence.packpolish.mixin.obscure_tooltips;

import dev.convergence.packpolish.Tooltips;
import dev.obscuria.tooltips.client.TooltipState;
import dev.obscuria.tooltips.client.tooltip.layout.AbstractHeaderLayout;
import java.util.List;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = AbstractHeaderLayout.class, remap = false)
abstract class AbstractHeaderLayoutMixin {
    /** All three layouts build their header here, so the bar is in the plain tooltip and in both previews. */
    @Inject(method = "makeHeader", at = @At("RETURN"))
    private void packpolish$bar(TooltipState state, List<ClientTooltipComponent> in, Font font, CallbackInfoReturnable<List<ClientTooltipComponent>> cir) {
        List<ClientTooltipComponent> lines = cir.getReturnValue();
        ClientTooltipComponent bar = Tooltips.bar(state.stack, lines, font);
        if (bar != null) lines.add(Math.min(1, lines.size()), bar);
    }
}
