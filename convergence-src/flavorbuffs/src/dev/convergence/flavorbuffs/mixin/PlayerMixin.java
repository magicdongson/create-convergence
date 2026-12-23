package dev.convergence.flavorbuffs.mixin;

import dev.convergence.flavorbuffs.Overeating;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** A full player may eat on. */
@Mixin(Player.class)
abstract class PlayerMixin {
    @Inject(method = "canEat", at = @At("RETURN"), cancellable = true)
    private void flavorbuffs$full(boolean always, CallbackInfoReturnable<Boolean> cir) {
        if (!cir.getReturnValueZ() && Overeating.allow((Player) (Object) this)) cir.setReturnValue(true);
    }
}
