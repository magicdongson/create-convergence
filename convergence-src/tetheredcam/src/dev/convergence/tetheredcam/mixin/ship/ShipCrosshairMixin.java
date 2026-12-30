package dev.convergence.tetheredcam.mixin.ship;

import com.github.exopandora.shouldersurfing.client.renderer.CrosshairRenderer;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import dev.convergence.tetheredcam.Ships;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** The crosshair is drawn on the block of a ship it points at. */
@Mixin(value = CrosshairRenderer.class, remap = false)
public abstract class ShipCrosshairMixin {
    @ModifyExpressionValue(method = "computeCrosshairOffset", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/phys/HitResult;getLocation()Lnet/minecraft/world/phys/Vec3;"))
    private static Vec3 tetheredcam$ship(Vec3 at) { return Ships.inWorld(at); }
}
