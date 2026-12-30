package dev.convergence.throwbackfit.mixin;

import dev.convergence.throwbackfit.Worms;
import net.mcreator.throwback.procedures.WormPhaseNoCollisionProcedure;
import net.neoforged.neoforge.event.tick.EntityTickEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** The same rule, without building a tag from text for every entity each tick. */
@Mixin(value = WormPhaseNoCollisionProcedure.class, remap = false)
abstract class WormTickMixin {
    @Inject(method = "onEntityTick", at = @At("HEAD"), cancellable = true, remap = false)
    private static void throwbackfit$guard(EntityTickEvent.Pre e, CallbackInfo ci) { if (!Worms.passes(e.getEntity())) ci.cancel(); }
}
