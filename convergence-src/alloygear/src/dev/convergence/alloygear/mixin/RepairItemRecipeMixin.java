package dev.convergence.alloygear.mixin;

import dev.convergence.alloygear.ModularHooks;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RepairItemRecipe;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Two worn tools in the crafting grid do not make a better one. */
@Mixin(RepairItemRecipe.class)
abstract class RepairItemRecipeMixin {
    @Inject(method = "canCombine", at = @At("HEAD"), cancellable = true)
    private static void alloygear$onlyPress(ItemStack a, ItemStack b, CallbackInfoReturnable<Boolean> cir) {
        if (ModularHooks.onlyPress(a) || ModularHooks.onlyPress(b)) cir.setReturnValue(false);
    }
}
