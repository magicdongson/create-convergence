package dev.convergence.tetheredcam.mixin;

import dev.convergence.tetheredcam.Freecam;
import net.minecraft.client.ToggleKeyMapping;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** With "Sneak: Toggle", sneak still has to be held to fly down. */
@Mixin(ToggleKeyMapping.class)
public abstract class ToggleKeyMappingMixin {
    @Inject(method = "setDown", at = @At("HEAD"), cancellable = true)
    private void tetheredcam$hold(boolean down, CallbackInfo ci) {
        if (!Freecam.active()) return;
        ((KeyMappingAccess) this).tetheredcam$set(down);
        ci.cancel();
    }
}
