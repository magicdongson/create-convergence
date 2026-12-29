package dev.convergence.shaderfixes;

import net.minecraft.client.RecipeBookCategories;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.crafting.RecipeType;
import net.neoforged.neoforge.client.event.RegisterRecipeBookCategoriesEvent;

/** Mods must say where their recipes stand in Minecraft's recipe book. Those that forgot got a warning for each recipe at each join.
 *  Here every such kind is told to be in no category, which is what Minecraft does with them anyway. Runs first: a mod's own word wins. */
final class RecipeKinds {
    private RecipeKinds() {}

    static void register(RegisterRecipeBookCategoriesEvent event) {
        BuiltInRegistries.RECIPE_TYPE.entrySet().forEach(e -> {
            if (!e.getKey().location().getNamespace().equals("minecraft")) event.registerRecipeCategoryFinder(e.getValue(), r -> RecipeBookCategories.UNKNOWN);
        });
        try {   // Kaleidoscope Chinese Food does not even register its kinds, so they are not in the list above
            for (var f : Class.forName("com.bmt.kaleidoscope_chinesefood.init.ModRecipes").getFields())
                if (f.get(null) instanceof RecipeType<?> t) event.registerRecipeCategoryFinder(t, r -> RecipeBookCategories.UNKNOWN);
        } catch (ReflectiveOperationException | LinkageError e) { /* not installed */ }
    }
}
