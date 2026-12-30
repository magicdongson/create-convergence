package dev.convergence.tetheredcam.mixin.ship;

import com.github.exopandora.shouldersurfing.client.world.phys.ObjectPicker;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import dev.convergence.tetheredcam.Ships;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** How far the block of a ship under the crosshair is decides how far mobs are looked for. */
@Mixin(value = ObjectPicker.class, remap = false)
public abstract class ShipPickMixin {
    @ModifyExpressionValue(method = "pick", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/phys/BlockHitResult;getLocation()Lnet/minecraft/world/phys/Vec3;"))
    private Vec3 tetheredcam$ship(Vec3 at) { return Ships.inWorld(at); }
}
