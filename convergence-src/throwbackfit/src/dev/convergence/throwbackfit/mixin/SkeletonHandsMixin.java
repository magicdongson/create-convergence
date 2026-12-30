package dev.convergence.throwbackfit.mixin;

import net.mcreator.throwback.procedures.SkeletonSpawningProcedure;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** It took the bow from 12% of all skeletons at every loading of their chunk. Hands does it instead. */
@Mixin(value = SkeletonSpawningProcedure.class, remap = false)
abstract class SkeletonHandsMixin {
    @Inject(method = "onEntitySpawned", at = @At("HEAD"), cancellable = true, remap = false)
    private static void throwbackfit$free(net.neoforged.neoforge.event.entity.EntityJoinLevelEvent e, CallbackInfo ci) { ci.cancel(); }
}
