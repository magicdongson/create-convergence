package dev.convergence.shaderfixes.mixin;

import io.redspace.ironsspellbooks.registries.ComponentRegistry;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Extra Mod Integrations lists arcane anvil upgrades for every upgrade orb item, also one whose stack has no orb type.
 *  That one crashed its whole Iron's Spells plugin in EMI, so it is left out. The target is the "is this an orb" test. */
@Mixin(targets = "com.kneelawk.exmi.isns.recipe.ArcaneAnvilEmiRecipe", remap = false)
public abstract class ExmiUpgradeOrbMixin {
    @Inject(method = "lambda$getUpgradeRecipes$5", at = @At("RETURN"), cancellable = true, remap = false)
    private static void shaderfixes$onlyTypedOrbs(Item item, CallbackInfoReturnable<Boolean> cir) {
        if (cir.getReturnValueZ() && !new ItemStack(item).has(ComponentRegistry.UPGRADE_ORB_TYPE)) cir.setReturnValue(false);
    }
}
