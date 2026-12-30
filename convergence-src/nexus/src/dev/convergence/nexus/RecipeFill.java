package dev.convergence.nexus;

import dev.convergence.nexus.compat.RecipeSources;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.ShapedRecipe;

/**
 * The recipe book's arithmetic. The client uses it to tell what can be made; the server does it again from its own slots and is the
 * only side that moves items. Items only ever move between slots of the menu, so none can appear or vanish.
 */
public final class RecipeFill {
    private RecipeFill() {}

    /** Where the ingredients of a recipe go. */
    public record Plan(List<Ingredient> need, int[] cell) {}

    /** Equal items added together. */
    public static final class Pool {
        public final List<ItemStack> kinds = new ArrayList<>();
        private final List<Integer> counts = new ArrayList<>();

        public static Pool of(NexusMenu m, boolean grid) {
            Pool p = new Pool();
            for (Slot s : RecipeSources.of(m)) if (s.mayPickup(m.player)) p.add(s.getItem());
            if (grid) for (Slot s : m.slotsOf(NexusMenu.G_CRAFT)) p.add(s.getItem());
            // plain items are used up before ones that carry something special
            Integer[] order = new Integer[p.kinds.size()];
            Arrays.setAll(order, i -> i);
            Arrays.sort(order, Comparator.comparingInt((Integer i) -> p.kinds.get(i).getComponentsPatch().isEmpty() ? 0 : 1));
            Pool q = new Pool();
            for (int i : order) { q.kinds.add(p.kinds.get(i)); q.counts.add(p.counts.get(i)); }
            return q;
        }

        /** Kinds that are known to differ from each other, such as the contents of a storage network. */
        public static Pool of(List<ItemStack> kinds, List<Integer> counts) {
            Pool p = new Pool();
            for (int i = 0; i < kinds.size(); i++) if (usable(kinds.get(i))) { p.kinds.add(kinds.get(i)); p.counts.add(counts.get(i)); }
            return p;
        }

        private Map<Item, int[]> byItem;

        /** The kinds this ingredient takes, in the pool's order. Large pools are looked up by item instead of being tried one by one. */
        public int[] fitting(Ingredient g) {
            ItemStack[] any = g.getItems();
            if (any.length == 0 || kinds.size() < 64) return java.util.stream.IntStream.range(0, kinds.size()).filter(k -> g.test(kinds.get(k))).toArray();
            if (byItem == null) {
                Map<Item, int[]> m = new java.util.IdentityHashMap<>();
                for (int i = 0; i < kinds.size(); i++) {
                    int n = i;
                    m.merge(kinds.get(i).getItem(), new int[]{i}, (a, b) -> { int[] c = Arrays.copyOf(a, a.length + 1); c[a.length] = n; return c; });
                }
                byItem = m;
            }
            var items = new java.util.HashSet<Item>();
            var out = java.util.stream.IntStream.builder();
            for (ItemStack s : any) if (items.add(s.getItem()) && byItem.get(s.getItem()) instanceof int[] l) for (int k : l) if (g.test(kinds.get(k))) out.add(k);
            return out.build().sorted().toArray();
        }

        private void add(ItemStack s) {
            if (!usable(s)) return;
            for (int i = 0; i < kinds.size(); i++)
                if (ItemStack.isSameItemSameComponents(kinds.get(i), s)) { counts.set(i, counts.get(i) + s.getCount()); return; }
            kinds.add(s.copyWithCount(1));
            counts.add(s.getCount());
        }

        /** Changes when the player's items do. */
        public int signature() {
            int h = 1;
            for (int i = 0; i < kinds.size(); i++) h = 31 * (31 * h + ItemStack.hashItemAndComponents(kinds.get(i))) + counts.get(i);
            return h;
        }
    }

    /** Named, enchanted, worn or filled things are never spent by the book. */
    private static boolean usable(ItemStack s) {
        if (s.isEmpty() || s.isEnchanted() || s.has(DataComponents.CUSTOM_NAME)) return false;
        if (s.isDamaged() && !s.hasCraftingRemainingItem()) return false;
        var box = s.get(DataComponents.CONTAINER);
        if (box != null && box.nonEmptyItems().iterator().hasNext()) return false;
        var bundle = s.get(DataComponents.BUNDLE_CONTENTS);
        return bundle == null || bundle.isEmpty();
    }

    /** @return null if the recipe does not fit the grid or cannot be laid out */
    public static Plan plan(CraftingRecipe r, boolean large) {
        if (r.isSpecial()) return null;
        int size = large ? 3 : 2;
        List<Ingredient> all = r.getIngredients(), need = new ArrayList<>();
        int w = size;
        if (r instanceof ShapedRecipe s) {
            w = s.getWidth();
            if (w > size || s.getHeight() > size) return null;
        } else if (all.size() > size * size) return null;
        int[] cell = new int[all.size()];
        for (int i = 0; i < all.size(); i++) {
            Ingredient g = all.get(i);
            if (g == null || g.isEmpty()) continue;
            cell[need.size()] = i / w * 3 + i % w;
            need.add(g);
        }
        return need.isEmpty() ? null : new Plan(need, Arrays.copyOf(cell, need.size()));
    }

    /** Which kind of item goes into each cell when every cell gets {@code times} items, or null if there is not enough. */
    public static int[] assign(Plan plan, Pool pool, int times) {
        int n = plan.need.size(), kinds = pool.kinds.size();
        int[] got = new int[n], left = new int[kinds];
        Arrays.fill(got, -1);
        for (int k = 0; k < kinds; k++) left[k] = pool.kinds.get(k).getMaxStackSize() < times ? 0 : pool.counts.get(k) / times;
        int[][] fit = new int[n][];
        for (int i = 0; i < n; i++) {
            for (int j = 0; j < i && fit[i] == null; j++) if (plan.need.get(j) == plan.need.get(i)) fit[i] = fit[j];
            if (fit[i] == null) fit[i] = pool.fitting(plan.need.get(i));
            if (fit[i].length == 0) return null;
        }
        for (int i = 0; i < n; i++) if (!place(fit, i, got, left, new boolean[kinds])) return null;
        return got;
    }

    /** Matching with exchanges: an earlier cell gives up its item if it can use another one. */
    private static boolean place(int[][] fit, int i, int[] got, int[] left, boolean[] seen) {
        for (int k : fit[i]) {
            if (seen[k]) continue;
            seen[k] = true;
            if (left[k] > 0) { left[k]--; got[i] = k; return true; }
            for (int j = 0; j < got.length; j++)
                if (got[j] == k && place(fit, j, got, left, seen)) { got[i] = k; return true; }
        }
        return false;
    }

    private static List<ItemStack> layout(Plan plan, Pool pool, int[] kind) {
        List<ItemStack> l = new ArrayList<>();
        for (int i = 0; i < 9; i++) l.add(ItemStack.EMPTY);
        for (int i = 0; i < kind.length; i++) l.set(plan.cell[i], pool.kinds.get(kind[i]));
        return l;
    }

    /** Server. Puts the ingredients into the grid: once, once more if they are there already, or as often as possible. */
    static void fill(ServerPlayer p, NexusMenu m, ResourceLocation id, boolean most) {
        var holder = id == null ? null : p.server.getRecipeManager().byKey(id).orElse(null);
        if (holder == null || !(holder.value() instanceof CraftingRecipe r)) return;
        Plan plan = plan(r, m.largeGrid());
        if (plan == null) return;
        List<Slot> grid = m.slotsOf(NexusMenu.G_CRAFT);
        int times = 1;
        if (r.matches(CraftingInput.of(3, 3, grid.stream().map(Slot::getItem).toList()), p.level())) {
            times = 64;
            for (Slot s : grid) if (s.hasItem()) times = Math.min(times, s.getItem().getCount());
            times++;
        }
        Pool pool = Pool.of(m, true);
        if (most) for (times = 64; times > 1 && assign(plan, pool, times) == null; ) times--;
        int[] kind = assign(plan, pool, times);
        if (kind == null || !r.matches(CraftingInput.of(3, 3, layout(plan, pool, kind)), p.level())) return;
        if (!m.returnGrid()) return; // no room in the inventory: what was moved is safe there, the rest stays in the grid
        pool = Pool.of(m, false);
        kind = assign(plan, pool, times);
        if (kind == null) return;
        RecipeChoice.remember(p, id); // these items may fit another recipe too
        List<Slot> from = RecipeSources.of(m);
        for (int i = 0; i < kind.length; i++) {
            ItemStack want = pool.kinds.get(kind[i]), have = ItemStack.EMPTY;
            for (Slot s : from) {
                int missing = times - have.getCount();
                if (missing <= 0) break;
                if (!s.mayPickup(p) || !ItemStack.isSameItemSameComponents(s.getItem(), want)) continue;
                ItemStack part = s.remove(missing);
                s.setChanged();
                if (have.isEmpty()) have = part; else have.grow(part.getCount());
            }
            grid.get(plan.cell[i]).set(have);
        }
    }
}
