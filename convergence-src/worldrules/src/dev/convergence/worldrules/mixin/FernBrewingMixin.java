package dev.convergence.worldrules.mixin;

import net.neoforged.neoforge.event.brewing.RegisterBrewingRecipesEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Sun and ice ferns make tea in this pack (Wild Orchard), so Legendary Survival adds none of its potions to the brewing stand. */
@Pseudo
@Mixin(targets = "sfiomn.legendarysurvivaloverhaul.registry.MobEffectRegistry", remap = false)
public abstract class FernBrewingMixin {
    @Inject(method = "registerBrewingRecipes", at = @At("HEAD"), cancellable = true, remap = false)
    private static void worldrules$teaInstead(RegisterBrewingRecipesEvent event, CallbackInfo ci) {
        ci.cancel();
    }
}
