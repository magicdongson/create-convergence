package dev.convergence.firebox.mixin;

import com.simibubi.create.AllBlocks;
import com.simibubi.create.content.processing.basin.BasinRecipe;
import com.simibubi.create.content.processing.recipe.HeatCondition;
import dev.convergence.firebox.Firebox;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** The recipe page names and shows the Firebox and the Blaze Burner where it would say that no heat is needed. */
@Mixin(targets = "com.simibubi.create.compat.jei.category.BasinCategory", remap = false)
public abstract class BasinCategoryMixin {
    @Redirect(method = "draw(Lcom/simibubi/create/content/processing/basin/BasinRecipe;Lmezz/jei/api/gui/ingredient/IRecipeSlotsView;Lnet/minecraft/client/gui/GuiGraphics;DD)V",
        at = @At(value = "INVOKE", target = "Lcom/simibubi/create/content/processing/recipe/HeatCondition;getTranslationKey()Ljava/lang/String;"), remap = false)
    private String firebox$name(HeatCondition heat, BasinRecipe recipe, IRecipeSlotsView slots, GuiGraphics gui, double x, double y) {
        return Firebox.needsFirebox(recipe) ? "recipe.heat_requirement.firebox" : heat.getTranslationKey();
    }

    /** Where Create shows its burner. As catalysts, so that asking what either block is used for leads here. */
    @Inject(method = "setRecipe(Lmezz/jei/api/gui/builder/IRecipeLayoutBuilder;Lcom/simibubi/create/content/processing/basin/BasinRecipe;Lmezz/jei/api/recipe/IFocusGroup;)V",
        at = @At("TAIL"), remap = false)
    private void firebox$show(IRecipeLayoutBuilder page, BasinRecipe recipe, IFocusGroup focuses, CallbackInfo ci) {
        if (!Firebox.needsFirebox(recipe)) return;
        page.addSlot(RecipeIngredientRole.CATALYST, 134, 81).addItemStack(new ItemStack(Firebox.ITEM.get()));
        page.addSlot(RecipeIngredientRole.CATALYST, 153, 81).addItemStack(AllBlocks.BLAZE_BURNER.asStack());
    }
}
