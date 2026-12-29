package dev.convergence.packpolish.mixin.ftblibrary;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.ftb.mods.ftblibrary.ui.BaseScreen;
import dev.ftb.mods.ftblibrary.ui.ScreenWrapper;
import dev.ftb.mods.ftblibrary.util.client.PositionedIngredient;
import java.util.List;
import java.util.Optional;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

/** Quest screens show an item's tooltip as mere lines. With the item given along, it is the same tooltip as in the inventory. */
@Mixin(value = ScreenWrapper.class, remap = false)
abstract class ScreenWrapperMixin {
    @Shadow @Final private BaseScreen wrappedGui;

    @WrapOperation(method = "render", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiGraphics;renderTooltip(Lnet/minecraft/client/gui/Font;Ljava/util/List;Ljava/util/Optional;II)V"))
    private void packpolish$item(GuiGraphics g, Font font, List<Component> lines, Optional<TooltipComponent> image, int x, int y, Operation<Void> original) {
        if (image.isEmpty() && !lines.isEmpty() && wrappedGui.getIngredientUnderMouse().map(PositionedIngredient::ingredient).orElse(null) instanceof ItemStack s
            && !s.isEmpty() && lines.getFirst().getString().equals(s.getHoverName().getString())) image = s.getTooltipImage();
        original.call(g, font, lines, image, x, y);
    }
}
