package dev.convergence.nexus.mixin;

import dev.convergence.nexus.client.Stations;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Tells {@link Stations} when a screen draws its background and its texts. */
@Mixin(AbstractContainerScreen.class)
abstract class StationScreenMixin {
    private static final String BG = "Lnet/minecraft/client/gui/screens/inventory/AbstractContainerScreen;renderBg(Lnet/minecraft/client/gui/GuiGraphics;FII)V";
    private static final String LABELS = "Lnet/minecraft/client/gui/screens/inventory/AbstractContainerScreen;renderLabels(Lnet/minecraft/client/gui/GuiGraphics;II)V";

    @Inject(method = "renderBackground", at = @At(value = "INVOKE", target = BG))
    private void nexus$back(GuiGraphics g, int mx, int my, float partial, CallbackInfo ci) { Stations.beginBack((AbstractContainerScreen<?>) (Object) this); }
    @Inject(method = "renderBackground", at = @At(value = "INVOKE", target = BG, shift = At.Shift.AFTER))
    private void nexus$backDone(GuiGraphics g, int mx, int my, float partial, CallbackInfo ci) { Stations.endBack(); }
    @Inject(method = "render", at = @At(value = "INVOKE", target = LABELS))
    private void nexus$words(GuiGraphics g, int mx, int my, float partial, CallbackInfo ci) { Stations.beginWords((AbstractContainerScreen<?>) (Object) this); }
    @Inject(method = "render", at = @At(value = "INVOKE", target = LABELS, shift = At.Shift.AFTER))
    private void nexus$wordsDone(GuiGraphics g, int mx, int my, float partial, CallbackInfo ci) { Stations.endWords(); }
}
