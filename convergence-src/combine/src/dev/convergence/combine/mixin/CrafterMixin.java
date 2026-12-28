package dev.convergence.combine.mixin;

import com.simibubi.create.content.kinetics.crafter.RecipeGridHandler;
import dev.convergence.combine.CarryOver;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Mechanical crafters: a combined item keeps the enchantments, upgrades and parts of what went in. */
@Mixin(value = RecipeGridHandler.class, remap = false)
public class CrafterMixin {
    @Inject(method = "tryToApplyRecipe", at = @At("RETURN"))
    private static void combine$keep(Level level, RecipeGridHandler.GroupedItems items, CallbackInfoReturnable<ItemStack> cir) {
        ItemStack result = cir.getReturnValue();
        if (result != null && !result.isEmpty()) CarryOver.onto(result, ((GroupedItemsAccessor) (Object) items).combine$grid().values());
    }
}
