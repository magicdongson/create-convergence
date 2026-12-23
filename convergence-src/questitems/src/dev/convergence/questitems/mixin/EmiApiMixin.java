package dev.convergence.questitems.mixin;

import dev.convergence.questitems.QuestItems;
import dev.emi.emi.api.EmiApi;
import dev.emi.emi.api.recipe.EmiRecipe;
import dev.emi.emi.api.recipe.EmiRecipeCategory;
import dev.emi.emi.api.stack.EmiIngredient;
import dev.emi.emi.runtime.EmiHistory;
import dev.emi.emi.runtime.EmiSidebars;
import dev.emi.emi.screen.RecipeScreen;
import dev.ftb.mods.ftblibrary.ui.IScreenWrapper;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** From any other screen EMI opens the inventory first and goes back to that. From the quest book it now goes back to the book. */
@Mixin(value = EmiApi.class, remap = false)
public abstract class EmiApiMixin {
    @Inject(method = "setPages", at = @At("HEAD"), cancellable = true, remap = false)
    private static void questitems$fromTheBook(Map<EmiRecipeCategory, List<EmiRecipe>> recipes, EmiIngredient stack, CallbackInfo ci) {
        Minecraft mc = Minecraft.getInstance();
        Screen from = mc.screen;
        if (!(from instanceof IScreenWrapper) || mc.player == null) return;
        ci.cancel();
        Map<EmiRecipeCategory, List<EmiRecipe>> pages = new HashMap<>(recipes);
        pages.values().removeIf(List::isEmpty);
        if (pages.isEmpty()) return;
        EmiSidebars.lookup(stack);
        QuestItems.leaving(from);
        EmiHistory.clear();
        EmiHistory.push(from);
        mc.setScreen(new RecipeScreen(new InventoryScreen(mc.player), pages));
    }
}
