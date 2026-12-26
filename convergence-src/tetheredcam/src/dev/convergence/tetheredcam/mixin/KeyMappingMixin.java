package dev.convergence.tetheredcam.mixin;

import dev.convergence.tetheredcam.Freecam;
import net.minecraft.client.KeyMapping;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** While the camera flies, nobody else sees the movement keys: neither the body nor a train or airship it steers. */
@Mixin(KeyMapping.class)
public abstract class KeyMappingMixin {
    @Inject(method = "isDown", at = @At("HEAD"), cancellable = true)
    private void tetheredcam$hide(CallbackInfoReturnable<Boolean> cir) {
        if (Freecam.hides((KeyMapping) (Object) this)) cir.setReturnValue(false);
    }
}
