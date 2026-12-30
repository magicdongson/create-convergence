package dev.convergence.tetheredcam.mixin.ship;

import com.github.exopandora.shouldersurfing.client.ShoulderSurfing;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import dev.convergence.tetheredcam.Ships;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** The body turns to the block of a ship under the crosshair. */
@Mixin(value = ShoulderSurfing.class, remap = false)
public abstract class ShipAimMixin {
    @ModifyExpressionValue(method = "lookAtCrosshairTargetInternal", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/phys/HitResult;getLocation()Lnet/minecraft/world/phys/Vec3;"))
    private Vec3 tetheredcam$ship(Vec3 at) { return Ships.inWorld(at); }
}
