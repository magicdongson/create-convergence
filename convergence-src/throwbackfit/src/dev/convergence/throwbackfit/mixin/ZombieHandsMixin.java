package dev.convergence.throwbackfit.mixin;

import net.mcreator.throwback.procedures.ZombieSpawningProcedure;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** It armed 15% of all zombies again at every loading of their chunk, whatever they held. Hands does it instead. */
@Mixin(value = ZombieSpawningProcedure.class, remap = false)
abstract class ZombieHandsMixin {
    @Inject(method = "onEntitySpawned", at = @At("HEAD"), cancellable = true, remap = false)
    private static void throwbackfit$free(net.neoforged.neoforge.event.entity.EntityJoinLevelEvent e, CallbackInfo ci) { ci.cancel(); }
}
