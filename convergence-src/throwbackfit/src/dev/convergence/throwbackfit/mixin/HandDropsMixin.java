package dev.convergence.throwbackfit.mixin;

import net.mcreator.throwback.procedures.ZombieDiesProcedure;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** 15% of all zombies and skeletons left a weapon they never held. The few that carry one drop it by the game's own rule. */
@Mixin(value = ZombieDiesProcedure.class, remap = false)
abstract class HandDropsMixin {
    @Inject(method = "onEntityDeath", at = @At("HEAD"), cancellable = true, remap = false)
    private static void throwbackfit$free(net.neoforged.neoforge.event.entity.living.LivingDeathEvent e, CallbackInfo ci) { ci.cancel(); }
}
