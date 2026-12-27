package dev.convergence.nexus.mixin;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import dev.convergence.nexus.Belt;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

/** Only one slot has the selection frame: the hotbar loses it while the tool slot is selected. */
@Mixin(Gui.class)
abstract class HotbarMixin {
    @Shadow @Final private static ResourceLocation HOTBAR_SELECTION_SPRITE;

    @WrapWithCondition(method = "renderItemHotbar", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiGraphics;blitSprite(Lnet/minecraft/resources/ResourceLocation;IIII)V"))
    private boolean nexus$frame(GuiGraphics g, ResourceLocation sprite, int x, int y, int w, int h) {
        var p = Minecraft.getInstance().player;
        return p == null || !Belt.active(p) || !sprite.equals(HOTBAR_SELECTION_SPRITE);
    }
}
