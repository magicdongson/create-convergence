package dev.convergence.tetheredcam.mixin.ship;

import com.github.exopandora.shouldersurfing.api.client.IShoulderSurfing;
import com.github.exopandora.shouldersurfing.api.client.Perspective;
import dev.convergence.tetheredcam.Ships;
import net.minecraft.client.CameraType;
import net.minecraft.client.Options;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Shoulder Surfing knows three views and would end the game with a fourth, so this comes first. */
@Mixin(value = Options.class, priority = 500)
public abstract class ShipViewMixin {
    @Shadow private CameraType cameraType;

    @Inject(method = "setCameraType", at = @At("HEAD"), cancellable = true)
    private void tetheredcam$ship(CameraType to, CallbackInfo ci) {
        if (!Ships.added(to)) return;
        var s = IShoulderSurfing.getInstance();
        if (s.isShoulderSurfing()) s.changePerspective(Perspective.THIRD_PERSON_BACK);
        cameraType = to;
        ci.cancel();
    }
}
