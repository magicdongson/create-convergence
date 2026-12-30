package dev.convergence.nexus.mixin;

import dev.convergence.nexus.client.HudCards;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Create Atmospherics' greenhouse card: only while Tab is held, and in the left corner instead of over the minimap. The mod has no setting for either. */
@Pseudo
@Mixin(targets = "com.enzonic.aeronauticswinds.client.GreenhouseGoggleHudOverlay", remap = false)
abstract class GreenhouseCardMixin {
    @Shadow(remap = false) private static float overlayAlpha;
    @Shadow(remap = false) private static int lastCheckTick;

    @Inject(method = "render", at = @At("HEAD"), cancellable = true, require = 0, remap = false)
    private void nexus$held(GuiGraphics g, DeltaTracker d, CallbackInfo ci) {
        if (!HudCards.held()) { overlayAlpha = 0; ci.cancel(); return; }
        var p = Minecraft.getInstance().player;
        if (p != null && p.tickCount < lastCheckTick) lastCheckTick = p.tickCount - 100; // a new life or world counts from 0; the old greenhouse would stay on the card
    }

    @ModifyVariable(method = "render", at = @At("STORE"), index = 16, require = 0, remap = false)
    private int nexus$left(int x) { return HudCards.EDGE; }

    @ModifyVariable(method = "render", at = @At("STORE"), index = 17, require = 0, remap = false)
    private int nexus$top(int y) { return HudCards.greenhouseY(); }
}
