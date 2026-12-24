package dev.convergence.flavorbuffs;

import dev.emi.emi.api.EmiEntrypoint;
import dev.emi.emi.api.EmiPlugin;
import dev.emi.emi.api.EmiRegistry;
import dev.emi.emi.api.recipe.EmiCraftingRecipe;
import dev.emi.emi.api.recipe.EmiRecipe;
import dev.emi.emi.api.recipe.EmiRecipeCategory;
import dev.emi.emi.api.recipe.handler.StandardRecipeHandler;
import dev.emi.emi.api.stack.Comparison;
import dev.emi.emi.api.stack.EmiIngredient;
import dev.emi.emi.api.stack.EmiStack;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.inventory.CraftingMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.ArrayList;
import java.util.List;

/**
 * Every food with every infusion as a recipe of its own, under a tab of their own: among the crafting recipes they would bury
 * what else redstone or gold is good for. The game itself only knows one recipe for each infusion (InfusingRecipe).
 */
@EmiEntrypoint
public final class InfusionEmi implements EmiPlugin {
    private static final EmiRecipeCategory CATEGORY = new EmiRecipeCategory(Infusions.id("infusing"), EmiStack.of(Infusions.WASHED_REDSTONE.get()));

    private static final class Infused extends EmiCraftingRecipe {
        Infused(EmiStack food, List<EmiIngredient> reagents, ItemStack out, String id) {
            super(with(food, reagents), EmiStack.of(out), Infusions.id("/infusing/" + id));
        }
        private static List<EmiIngredient> with(EmiStack food, List<EmiIngredient> reagents) {
            List<EmiIngredient> all = new ArrayList<>(List.of(food));
            all.addAll(reagents);
            return all;
        }
        @Override public EmiRecipeCategory getCategory() { return CATEGORY; }
        @Override public boolean canFit(int w, int h) { return input.size() <= w * h; }
    }

    @Override public void register(EmiRegistry r) {
        r.addCategory(CATEGORY);
        r.addWorkstation(CATEGORY, EmiStack.of(Items.CRAFTING_TABLE));
        // bread and Lasting Bread are two things here, or bread itself would seem to be made of bread and redstone
        Comparison byInfusion = Comparison.compareData(s -> s.getItemStack().get(Infusions.INFUSION.get()));
        List<Item> foods = BuiltInRegistries.ITEM.stream().filter(Drinks::consumable).filter(i -> !r.isStackDisabled(EmiStack.of(i))).toList();
        for (Item i : foods) r.setDefaultComparison(i, byInfusion);
        for (Infusion by : Infusion.ALL.values()) {
            List<EmiIngredient> reagents = by.reagents().stream().map(EmiIngredient::of).toList();
            if (reagents.stream().anyMatch(EmiIngredient::isEmpty)) continue;
            for (Item i : foods) {
                ItemStack food = new ItemStack(i);
                Infusion gets = by.addedTo(null, food.is(Drinks.COFFEE));
                if (gets != null) r.addRecipe(new Infused(EmiStack.of(food), reagents, InfusingRecipe.infuse(food, gets), by.id() + "/" + BuiltInRegistries.ITEM.getKey(i).toString().replace(':', '/')));
            }
        }
        r.addRecipeHandler(MenuType.CRAFTING, new StandardRecipeHandler<CraftingMenu>() {
            @Override public List<Slot> getInputSources(CraftingMenu m) { return m.slots.subList(1, 46); }
            @Override public List<Slot> getCraftingSlots(CraftingMenu m) { return m.slots.subList(1, 10); }
            @Override public Slot getOutputSlot(CraftingMenu m) { return m.slots.get(0); }
            @Override public boolean supportsRecipe(EmiRecipe e) { return e.getCategory() == CATEGORY; }
        });
    }
}
