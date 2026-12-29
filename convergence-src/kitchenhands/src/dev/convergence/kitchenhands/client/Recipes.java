package dev.convergence.kitchenhands.client;

import com.pockyl.diegesis.api.client.StationView;
import com.pockyl.diegesis.api.client.book.BookPage;
import com.pockyl.diegesis.api.client.book.BookSource;
import dev.convergence.kitchenhands.KitchenHands;
import dev.convergence.kitchenhands.Steps;
import dev.convergence.kitchenhands.Work;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeInput;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;

/** The book beside a station: everything it makes, straight from the game's recipes, so changed recipes show as they are. */
final class Recipes implements BookSource {
    private final KitchenHands.Kind kind;
    private List<BookPage> pages;

    Recipes(KitchenHands.Kind kind) { this.kind = kind; }

    @SuppressWarnings("unchecked")
    static List<RecipeHolder<Recipe<RecipeInput>>> all(Level level, KitchenHands.Kind kind) {
        List<RecipeHolder<Recipe<RecipeInput>>> l = new ArrayList<>();
        for (RecipeType<?> t : Steps.types(kind)) l.addAll(level.getRecipeManager().getAllRecipesFor((RecipeType<Recipe<RecipeInput>>) t));
        return l;
    }

    @Override
    public List<BookPage> pages(StationView view) {
        if (pages != null) return pages;
        pages = new ArrayList<>();
        for (var h : all(view.level(), kind)) {
            ItemStack made = Steps.result(h.value(), view.level().registryAccess());
            if (made.isEmpty()) continue;
            List<Ingredient> in = new ArrayList<>();
            Ingredient base = Steps.base(h.value()), dish = Steps.carrier(h.value());
            if (base != null) in.add(base);
            in.addAll(Steps.ingredients(h.value()));
            ItemStack[] with = dish.getItems();
            pages.add(new BookPage(h.id(), made, in, with.length == 0 ? List.of() : List.of(with[0]),
                    null, "", ""));
        }
        return pages;
    }

    @Override
    public void picked(StationView view, BookPage page, boolean shift) {
        if (!(page.key() instanceof ResourceLocation id)) return;
        var d = new CompoundTag();
        d.putString("recipe", id.toString());
        view.sendAction(Work.LAY, d);
    }

    @Override public String memory() { return "kitchenhands_" + kind.path(); }
    @Override public boolean hasFilter() { return true; }
}
