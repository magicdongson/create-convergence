package dev.convergence.worldrules.mixin;

import dev.convergence.worldrules.WorldRules;
import net.minecraft.world.item.crafting.Ingredient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** The same for Alloyed's steel armor, whose repair item is the supplier given to its armor material. */
@Pseudo
@Mixin(targets = "com.molybdenum.alloyed.common.item.ModArmourMaterials", remap = false)
public abstract class AlloyedArmorRepairMixin {
    @Inject(method = "lambda$static$0", at = @At("HEAD"), cancellable = true, remap = false)
    private static void worldrules$anySteel(CallbackInfoReturnable<Ingredient> cir) {
        cir.setReturnValue(Ingredient.of(WorldRules.STEEL));
    }
}
