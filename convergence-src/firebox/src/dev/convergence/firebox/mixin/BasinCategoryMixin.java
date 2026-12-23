package dev.convergence.firebox.mixin;

import com.simibubi.create.content.processing.basin.BasinRecipe;
import com.simibubi.create.content.processing.recipe.HeatCondition;
import dev.convergence.firebox.Firebox;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import net.minecraft.client.gui.GuiGraphics;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** The recipe page says "Needs a hot Firebox" where it would say that no heat is needed. */
@Mixin(targets = "com.simibubi.create.compat.jei.category.BasinCategory", remap = false)
public abstract class BasinCategoryMixin {
    @Redirect(method = "draw(Lcom/simibubi/create/content/processing/basin/BasinRecipe;Lmezz/jei/api/gui/ingredient/IRecipeSlotsView;Lnet/minecraft/client/gui/GuiGraphics;DD)V",
        at = @At(value = "INVOKE", target = "Lcom/simibubi/create/content/processing/recipe/HeatCondition;getTranslationKey()Ljava/lang/String;"), remap = false)
    private String firebox$name(HeatCondition heat, BasinRecipe recipe, IRecipeSlotsView slots, GuiGraphics gui, double x, double y) {
        return Firebox.needsFirebox(recipe) ? "recipe.heat_requirement.firebox" : heat.getTranslationKey();
    }
}
