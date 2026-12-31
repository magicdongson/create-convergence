package dev.convergence.finder.mixin;

import dev.convergence.finder.Finder;
import dev.emi.emi.search.EmiSearch;
import dev.emi.emi.search.Query;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Whatever EMI finds stays; what the words mean is added. The terminal of the pack uses the same class. */
@Mixin(value = EmiSearch.CompiledQuery.class, remap = false)
public abstract class CompiledQueryMixin {
    @Shadow @Final @Mutable public Query fullQuery;

    @Inject(method = "<init>", at = @At("RETURN"), remap = false)
    private void finder$meaning(String text, CallbackInfo ci) { fullQuery = Finder.extend(text, fullQuery); }
}
