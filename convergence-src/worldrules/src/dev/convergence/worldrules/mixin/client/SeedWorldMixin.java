// SPDX-License-Identifier: GPL-3.0-only
package dev.convergence.worldrules.mixin.client;

import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** On a server only the Overworld is drawn from the seed: BetterNether and BetterEnd change the ground of the other two, and the player's game does not know how. */
@Pseudo
@Mixin(targets = "mobius.voxyseedgen.net.SeedSharing", remap = false)
public abstract class SeedWorldMixin {
    @Inject(method = "sharedBasis", at = @At("HEAD"), cancellable = true, remap = false)
    private static void worldrules$overworld(ResourceKey<Level> dimension, CallbackInfoReturnable<Object> cir) { if (dimension != Level.OVERWORLD) cir.setReturnValue(null); }
}
