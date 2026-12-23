package dev.convergence.questitems;

import dev.architectury.fluid.FluidStack;
import dev.emi.emi.api.EmiApi;
import dev.emi.emi.api.stack.EmiStack;
import dev.emi.emi.config.EmiConfig;
import dev.emi.emi.runtime.EmiFavorites;
import dev.ftb.mods.ftblibrary.config.Tristate;
import dev.ftb.mods.ftblibrary.ui.input.Key;
import dev.ftb.mods.ftbquests.integration.RecipeModHelper;
import dev.ftb.mods.ftbquests.quest.QuestObjectBase;
import net.minecraft.world.item.ItemStack;

/** What FTB Quests asks of a recipe viewer: clicking a task opens its recipes, and EMI's favorite key works on it. */
final class EmiHelper implements RecipeModHelper {
    @Override public void refreshAll(Components component) {}
    @Override public void refreshRecipes(QuestObjectBase object) {}
    @Override public boolean isRecipeModAvailable() { return true; }
    @Override public String getHelperName() { return "EMI"; }

    @Override
    public void showRecipes(ItemStack stack) {
        QuestItems.show(stack, false);
    }

    @Override
    public void showRecipes(FluidStack stack) {
        if (!stack.isEmpty()) EmiApi.displayRecipes(EmiStack.of(stack.getFluid()));
    }

    @Override
    public boolean isBookmarkKey(Key key) {
        return EmiConfig.favorite.matchesKey(key.keyCode, key.scanCode);
    }

    @Override
    public Tristate toggleBookmark(ItemStack stack) {
        EmiStack emi = EmiStack.of(stack.copyWithCount(1));
        if (emi.isEmpty()) return Tristate.DEFAULT;
        if (EmiFavorites.removeFavorite(emi)) return Tristate.FALSE;
        EmiFavorites.addFavorite(emi);
        return Tristate.TRUE;
    }
}
