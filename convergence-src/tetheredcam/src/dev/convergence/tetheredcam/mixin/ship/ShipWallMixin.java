package dev.convergence.tetheredcam.mixin.ship;

import com.github.exopandora.shouldersurfing.api.client.world.phys.BlockCollisionPredicate;
import com.github.exopandora.shouldersurfing.api.client.world.phys.IObjectPicker;
import com.github.exopandora.shouldersurfing.client.ShoulderSurfingCamera;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.convergence.tetheredcam.Ships;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.BlockHitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** The camera stops at a ship's wall. */
@Mixin(value = ShoulderSurfingCamera.class, remap = false)
public abstract class ShipWallMixin {
    @WrapOperation(method = "maxZoom", at = @At(value = "INVOKE", target = "Lcom/github/exopandora/shouldersurfing/api/client/world/phys/IObjectPicker;clip(Lnet/minecraft/world/level/BlockGetter;Lnet/minecraft/world/level/ClipContext;Lcom/github/exopandora/shouldersurfing/api/client/world/phys/BlockCollisionPredicate;)Lnet/minecraft/world/phys/BlockHitResult;"))
    private static BlockHitResult tetheredcam$ship(IObjectPicker picker, BlockGetter level, ClipContext ray, BlockCollisionPredicate ignored, Operation<BlockHitResult> clip) {
        return Ships.clip(clip.call(picker, level, ray, ignored), level, ray, ignored);
    }
}
