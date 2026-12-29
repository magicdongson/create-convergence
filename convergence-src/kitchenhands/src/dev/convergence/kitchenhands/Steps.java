package dev.convergence.kitchenhands;

import com.github.ysbbbbbb.kaleidoscopecookery.api.blockentity.IPot;
import com.github.ysbbbbbb.kaleidoscopecookery.api.blockentity.IStockpot;
import com.github.ysbbbbbb.kaleidoscopecookery.block.kitchen.PotBlock;
import com.github.ysbbbbbb.kaleidoscopecookery.blockentity.kitchen.*;
import com.github.ysbbbbbb.kaleidoscopecookery.crafting.recipe.*;
import com.github.ysbbbbbb.kaleidoscopecookery.crafting.soupbase.SoupBaseManager;
import com.github.ysbbbbbb.kaleidoscopecookery.init.ModRecipes;
import com.github.ysbbbbbb.kaleidoscopecookery.init.tag.TagMod;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.block.entity.BlockEntity;

/** What goes into each station for a recipe, in order: for the recipe book and for laying a recipe in with one click. */
public final class Steps {
    private Steps() { }

    public static List<RecipeType<?>> types(KitchenHands.Kind k) {
        return switch (k) {
            case WOK -> List.of(ModRecipes.POT_RECIPE, ModRecipes.FLEX_POT_RECIPE);
            case STOCKPOT -> List.of(ModRecipes.STOCKPOT_RECIPE, ModRecipes.FLEX_STOCKPOT_RECIPE);
            case CHOPPING_BOARD -> List.of(ModRecipes.CHOPPING_BOARD_RECIPE);
            case MILLSTONE -> List.of(ModRecipes.MILLSTONE_RECIPE);
            case STEAMER -> List.of(ModRecipes.STEAMER_RECIPE);
            case SHAWARMA_SPIT -> List.of(RecipeType.CAMPFIRE_COOKING);
            case BAMBOO_TRAY -> List.of(ModRecipes.BAMBOO_TRAY_RECIPE);
            case TEAPOT -> List.of(ModRecipes.TEAPOT_RECIPE);
        };
    }

    /** The oil, the soup or the water a recipe starts with; null when it needs none. */
    public static Ingredient base(Recipe<?> r) {
        if (r instanceof PotRecipe || r instanceof FlexPotRecipe) return Ingredient.of(TagMod.OIL);
        ResourceLocation soup = r instanceof StockpotRecipe s ? s.soupBase() : r instanceof FlexStockpotRecipe f ? f.soupBase() : null;
        if (soup != null) return SoupBaseManager.containsSoupBase(soup) ? Ingredient.of(SoupBaseManager.getSoupBase(soup).getDisplayStack()) : null;
        if (r instanceof TeapotRecipe t) {
            var fluid = net.minecraft.core.registries.BuiltInRegistries.FLUID.get(t.teaFluid());
            return fluid.getBucket() == net.minecraft.world.item.Items.AIR ? null : Ingredient.of(fluid.getBucket());
        }
        return null;
    }

    public static List<Ingredient> ingredients(Recipe<?> r) {
        List<Ingredient> l = switch (r) {
            case PotRecipe p -> p.ingredients();
            case FlexPotRecipe p -> p.ingredients();
            case StockpotRecipe p -> p.ingredients();
            case FlexStockpotRecipe p -> p.ingredients();
            case MillstoneRecipe m -> List.of(m.ingredient());
            case TeapotRecipe t -> java.util.Collections.nCopies(Math.max(1, t.ingredientCount()), t.ingredient());
            default -> r.getIngredients();
        };
        return l.stream().filter(i -> !i.isEmpty()).toList();
    }

    /** What to serve it in, if it needs something. */
    public static Ingredient carrier(Recipe<?> r) {
        return switch (r) {
            case PotRecipe p -> p.carrier();
            case FlexPotRecipe p -> p.carrier();
            case StockpotRecipe p -> p.carrier();
            case FlexStockpotRecipe p -> p.carrier();
            default -> Ingredient.EMPTY;
        };
    }

    /** Nothing when the station already holds something: a second recipe on top would spoil both. */
    static List<Ingredient> of(KitchenHands.Kind k, Recipe<?> r, BlockEntity be) {
        if (!types(k).contains(r.getType())) return List.of();
        List<Ingredient> l = new ArrayList<>();
        switch (be) {
            case PotBlockEntity p -> {
                if (p.getStatus() != IPot.PUT_INGREDIENT || p.getInputs().stream().anyMatch(s -> !s.isEmpty())) return List.of();
                if (!p.getBlockState().getValue(PotBlock.HAS_OIL)) l.add(base(r));
            }
            case StockpotBlockEntity p -> {
                if (p.hasLid() || p.getStatus() > IStockpot.PUT_INGREDIENT || p.getInputs().stream().anyMatch(s -> !s.isEmpty())) return List.of();
                if (p.getStatus() == IStockpot.PUT_SOUP_BASE && base(r) != null) l.add(base(r));
            }
            case TeapotBlockEntity t -> {
                if (!t.getInput().isEmpty()) return List.of();
                if (!r.getType().equals(ModRecipes.TEAPOT_RECIPE)) return List.of();
                if (!t.getTeaFluidId().equals(((TeapotRecipe) r).teaFluid()) && base(r) != null) l.add(base(r));
                l.add(((TeapotRecipe) r).ingredient());
                return l;
            }
            case null, default -> { }
        }
        l.addAll(ingredients(r));
        return l;
    }

    public static ItemStack result(Recipe<?> r, net.minecraft.core.HolderLookup.Provider reg) {
        return switch (r) {
            case MillstoneRecipe m -> m.results().isEmpty() ? ItemStack.EMPTY : m.results().getFirst().stack().copy();
            case ChoppingBoardRecipe c -> c.getResults().isEmpty() ? ItemStack.EMPTY : c.getResults().getFirst().copy();
            default -> r.getResultItem(reg).copy();
        };
    }
}
