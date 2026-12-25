package dev.convergence.terminal;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.ShapedRecipe;

/** Which ingredient goes into which cell of a 3x3 grid, and which stored items can stand for them. */
public record RecipeLayout(List<Ingredient> need, int[] cell) {
    /** @return null if the recipe cannot be laid out */
    public static RecipeLayout of(CraftingRecipe r) {
        if (r.isSpecial()) return null;
        List<Ingredient> all = r.getIngredients(), need = new ArrayList<>();
        int w = 3;
        if (r instanceof ShapedRecipe s) {
            w = s.getWidth();
            if (w > 3 || s.getHeight() > 3) return null;
        } else if (all.size() > 9) return null;
        int[] cell = new int[all.size()];
        for (int i = 0; i < all.size(); i++) {
            Ingredient g = all.get(i);
            if (g == null || g.isEmpty()) continue;
            cell[need.size()] = i / w * 3 + i % w;
            need.add(g);
        }
        return need.isEmpty() ? null : new RecipeLayout(need, Arrays.copyOf(cell, need.size()));
    }

    /** Named, enchanted, worn or filled things are never spent on a recipe. */
    private static boolean usable(ItemStack s) {
        if (s.isEmpty() || s.isEnchanted() || s.has(DataComponents.CUSTOM_NAME)) return false;
        if (s.isDamaged() && !s.hasCraftingRemainingItem()) return false;
        var box = s.get(DataComponents.CONTAINER);
        if (box != null && box.nonEmptyItems().iterator().hasNext()) return false;
        var bundle = s.get(DataComponents.BUNDLE_CONTENTS);
        return bundle == null || bundle.isEmpty();
    }

    /** Adds up what is stored and what is carried, as far as the recipe can use it. Plain items come first, then those there are most of. */
    public List<StorageNetwork.Entry> pool(List<StorageNetwork.Entry> stored, List<ItemStack> carried) {
        Map<StorageNetwork.Key, long[]> m = new LinkedHashMap<>();
        for (var e : stored) if (usable(e.stack())) m.computeIfAbsent(new StorageNetwork.Key(e.stack()), k -> new long[1])[0] += e.count();
        for (ItemStack s : carried) if (usable(s)) m.computeIfAbsent(new StorageNetwork.Key(s.copyWithCount(1)), k -> new long[1])[0] += s.getCount();
        List<StorageNetwork.Entry> l = new ArrayList<>();
        m.forEach((k, c) -> { if (need.stream().anyMatch(n -> n.test(k.stack()))) l.add(new StorageNetwork.Entry(k.stack(), c[0])); });
        l.sort(java.util.Comparator.<StorageNetwork.Entry>comparingInt(e -> e.stack().getComponentsPatch().isEmpty() ? 0 : 1).thenComparingLong(e -> -e.count()));
        return l;
    }

    /** The kind of item for each ingredient when every cell gets {@code times} of it, or null if there is not enough. */
    public ItemStack[] assign(List<StorageNetwork.Entry> pool, int times) {
        int[] got = new int[need.size()];
        long[] left = new long[pool.size()];
        Arrays.fill(got, -1);
        for (int k = 0; k < left.length; k++) left[k] = pool.get(k).stack().getMaxStackSize() < times ? 0 : pool.get(k).count() / times;
        for (int i = 0; i < got.length; i++) if (!place(pool, i, got, left, new boolean[left.length])) return null;
        ItemStack[] out = new ItemStack[got.length];
        for (int i = 0; i < got.length; i++) out[i] = pool.get(got[i]).stack();
        return out;
    }

    /** An earlier cell gives its item up if it can use another one. */
    private boolean place(List<StorageNetwork.Entry> pool, int i, int[] got, long[] left, boolean[] seen) {
        for (int k = 0; k < seen.length; k++) {
            if (seen[k] || !need.get(i).test(pool.get(k).stack())) continue;
            seen[k] = true;
            if (left[k] > 0) { left[k]--; got[i] = k; return true; }
            for (int j = 0; j < got.length; j++)
                if (got[j] == k && place(pool, j, got, left, seen)) { got[i] = k; return true; }
        }
        return false;
    }
}
