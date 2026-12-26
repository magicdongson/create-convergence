package dev.convergence.nexustest;

import static dev.convergence.nexustest.NexusTest.*;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.ShapedRecipe;

/** Iron's own recipes next to the pack's (gen/modules/99x_irons_originals.py): each one is laid out in a crafting table and has to give
 *  its item, and the pack's version of it has to be there too. */
final class IronsRecipes {
    static void main() throws Exception {
        create();
        close();
        srv(p -> {
            var recipes = p.server.getRecipeManager();
            int n = 0;
            for (var h : recipes.getRecipes()) {
                if (!h.id().getNamespace().equals("convergence") || !h.id().getPath().startsWith("irons_original/")) continue;
                n++;
                String name = h.id().getPath().substring("irons_original/".length());
                ShapedRecipe r = (ShapedRecipe) h.value();
                List<ItemStack> grid = new ArrayList<>();
                for (var i : r.getIngredients()) grid.add(i.isEmpty() ? ItemStack.EMPTY : i.getItems()[0].copyWithCount(1));
                var input = CraftingInput.of(r.getWidth(), r.getHeight(), grid);
                var hit = recipes.getRecipeFor(RecipeType.CRAFTING, input, p.level());
                ItemStack out = hit.map(x -> x.value().assemble(input, p.registryAccess())).orElse(ItemStack.EMPTY);
                var want = r.getResultItem(p.registryAccess());
                check(name + " at the crafting table: " + hit.map(x -> x.id() + " gives " + BuiltInRegistries.ITEM.getKey(out.getItem())).orElse("nothing"),
                        !want.isEmpty() && ItemStack.isSameItem(out, want) && out.getCount() == want.getCount());
                var pack = recipes.byKey(ResourceLocation.fromNamespaceAndPath("irons_spellbooks", name));
                check(name + ", the pack's way: " + pack.map(x -> String.valueOf(BuiltInRegistries.RECIPE_TYPE.getKey(x.value().getType()))).orElse("missing"),
                        pack.isPresent() && ItemStack.isSameItem(pack.get().value().getResultItem(p.registryAccess()), want));
            }
            check(n + " of Iron's own recipes", n >= 30);
        });
    }
}
