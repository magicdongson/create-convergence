package dev.convergence.tetheredcam.mixin.ship;

import com.github.exopandora.shouldersurfing.api.client.Perspective;
import dev.convergence.tetheredcam.Ships;
import net.minecraft.client.CameraType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** For Shoulder Surfing a view of the ship is a view from behind. */
@Mixin(value = Perspective.class, remap = false)
public abstract class ShipPerspectiveMixin {
    @Inject(method = "of", at = @At("HEAD"), cancellable = true)
    private static void tetheredcam$ship(CameraType type, boolean shoulder, CallbackInfoReturnable<Perspective> ci) { if (Ships.added(type)) ci.setReturnValue(Perspective.THIRD_PERSON_BACK); }
}
