package dev.convergence.tetheredcam.mixin.ship;

import com.github.exopandora.shouldersurfing.client.InputHandler;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.convergence.tetheredcam.Ships;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Leaves F5 to the game where the next view is one of Sable's. */
@Mixin(value = InputHandler.class, remap = false)
public abstract class ShipKeyMixin {
    @WrapOperation(method = "tick", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/KeyMapping;consumeClick()Z"))
    private boolean tetheredcam$f5(KeyMapping k, Operation<Boolean> click) { return !(k == Minecraft.getInstance().options.keyTogglePerspective && Ships.next()) && click.call(k); }
}
