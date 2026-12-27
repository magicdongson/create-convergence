package dev.convergence.worldrules.mixin.client;

import dev.convergence.worldrules.client.Hearts;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Legendary Survival's own hearts, unless they are to stand in a row of their own: GuiHeartsMixin draws them with the others. */
@Pseudo
@Mixin(targets = "sfiomn.legendarysurvivaloverhaul.client.render.RenderHealthGui", remap = false)
public abstract class BrokenHeartsMixin {
    @Inject(method = "render", at = @At("HEAD"), cancellable = true)
    private static void worldrules$once(CallbackInfo ci) {
        if (Hearts.here()) ci.cancel();
    }
}
