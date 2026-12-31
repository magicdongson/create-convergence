package dev.convergence.finder.mixin;

import dev.convergence.finder.Finder;
import dev.emi.emi.search.EmiSearch;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** EMI makes its search index last, when the items and all recipes are there. Ours is made at the same moment. */
@Mixin(value = EmiSearch.class, remap = false)
public abstract class EmiSearchMixin {
    @Inject(method = "bake", at = @At("HEAD"), remap = false)
    private static void finder$bake(CallbackInfo ci) { Finder.bake(); }
}
