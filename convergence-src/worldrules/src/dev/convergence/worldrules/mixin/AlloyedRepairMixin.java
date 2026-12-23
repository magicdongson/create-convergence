package dev.convergence.worldrules.mixin;

import dev.convergence.worldrules.WorldRules;
import net.minecraft.world.item.crafting.Ingredient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Alloyed's steel tools were repaired with Alloyed's own steel ingot only. The pack has one steel, so any steel does it. */
@Pseudo
@Mixin(targets = "com.molybdenum.alloyed.common.item.ModItemTiers", remap = false)
public abstract class AlloyedRepairMixin {
    @Inject(method = "getRepairIngredient", at = @At("HEAD"), cancellable = true, remap = false)
    private void worldrules$anySteel(CallbackInfoReturnable<Ingredient> cir) {
        cir.setReturnValue(Ingredient.of(WorldRules.STEEL));
    }
}
