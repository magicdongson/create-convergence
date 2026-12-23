package dev.convergence.firebox.mixin;

import com.simibubi.create.content.processing.basin.BasinBlockEntity;
import com.simibubi.create.content.processing.basin.BasinRecipe;
import dev.convergence.firebox.Firebox;
import dev.convergence.firebox.FireboxBlock;
import net.minecraft.world.item.crafting.Recipe;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** The Firebox recipes ask for no heat as far as Create knows; without a hot Firebox under the Basin they do not run. */
@Mixin(value = BasinRecipe.class, remap = false)
public abstract class BasinRecipeMixin {
    @Inject(method = "apply(Lcom/simibubi/create/content/processing/basin/BasinBlockEntity;Lnet/minecraft/world/item/crafting/Recipe;Z)Z",
        at = @At("HEAD"), cancellable = true, remap = false)
    private static void firebox$needsHeat(BasinBlockEntity basin, Recipe<?> recipe, boolean test, CallbackInfoReturnable<Boolean> cir) {
        if (recipe instanceof BasinRecipe r && Firebox.needsFirebox(r)
            && (basin.getLevel() == null || !FireboxBlock.hot(basin.getLevel().getBlockState(basin.getBlockPos().below())))) cir.setReturnValue(false);
    }
}
