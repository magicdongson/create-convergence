package dev.convergence.worldrules.mixin;

import net.minecraft.world.entity.animal.horse.AbstractHorse;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Wan's Ancient Beasts 1.3.2: a Walker with a chest shows 7 rows of 7 places, but the game makes room for 3 rows only, so opening
 * it threw the player out of the world. This gives it the room its own menu asks for.
 */
@Mixin(AbstractHorse.class)
public abstract class WalkerChestMixin {
    @Inject(method = "getInventorySize()I", at = @At("HEAD"), cancellable = true)
    private void worldrules$walkerRoom(CallbackInfoReturnable<Integer> cir) {
        if (getClass().getName().equals("net.wanmine.wab.entity.Walker")) cir.setReturnValue(1 + 7 * 7);
    }
}
