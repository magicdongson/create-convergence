package dev.convergence.tetheredcam.mixin;

import dev.convergence.tetheredcam.Freecam;
import net.minecraft.client.renderer.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** No hands, no view from inside a block or a fire, and no swaying in front of the flying camera. */
@Mixin(GameRenderer.class)
public abstract class GameRendererMixin {
    @Inject(method = {"renderItemInHand", "bobView"}, at = @At("HEAD"), cancellable = true)
    private void tetheredcam$bodyless(CallbackInfo ci) { if (Freecam.active()) ci.cancel(); }
}
