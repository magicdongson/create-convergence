package dev.convergence.throwbackfit.mixin;

import net.mcreator.throwback.procedures.TreasureBagsGlowProcedure;
import net.neoforged.neoforge.event.tick.EntityTickEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** It asks whether a dropped item is a living entity, which is never so, after building a tag from text for every dropped item each tick. Boss Bags makes our bags glow. */
@Mixin(value = TreasureBagsGlowProcedure.class, remap = false)
abstract class BagGlowTickMixin {
    @Inject(method = "onEntityTick", at = @At("HEAD"), cancellable = true, remap = false)
    private static void throwbackfit$guard(EntityTickEvent.Pre e, CallbackInfo ci) { ci.cancel(); }
}
