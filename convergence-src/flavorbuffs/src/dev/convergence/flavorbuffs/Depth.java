package dev.convergence.flavorbuffs;

import net.minecraft.core.RegistryAccess;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Pattern;

/**
 * Processing depth of a food: how many crafting steps it takes from things that come from no recipe (drops, crops).
 * Raw beef 0, steak 1, a stew of steak 2, a platter of stews 3... Every recipe in the game counts, machines included.
 * Only food-like ingredients carry depth forward (a gold nugget does not make a golden carrot a 4-step dish).
 * The cheapest route wins, so an exotic alternative recipe cannot inflate a simple food.
 */
final class Depth {
    static final int MAX = 6;
    private static final Pattern FOODISH = Pattern.compile(
            "(^|_)(dough|flour|batter|sauce|cream|butter|cheese|paste|mince|patty|crust|syrup|sugar|salt|oil|spice|rice|noodles?|pasta|cuts?|slices?|fillets?|meat|broth|stock)($|_)");
    private static volatile Map<Item, Integer> memo = new HashMap<>();
    private static volatile Map<Item, List<List<Ingredient>>> producers;
    private static volatile RecipeManager source;

    static void clear() {
        producers = null;
        memo = new HashMap<>();
    }

    static int of(Item item, RecipeManager rm, RegistryAccess access) {
        if (rm == null || access == null) return 1;
        if (producers == null || source != rm) build(rm, access);
        synchronized (Depth.class) {
            return depth(item, new HashSet<>());
        }
    }

    private static synchronized void build(RecipeManager rm, RegistryAccess access) {
        Map<Item, List<List<Ingredient>>> p = new HashMap<>();
        for (RecipeHolder<?> h : rm.getRecipes()) {
            Recipe<?> r = h.value();
            ItemStack out;
            List<Ingredient> ins;
            try {
                if (r.isSpecial()) continue;
                out = r.getResultItem(access);
                ins = new ArrayList<>(r.getIngredients());
            } catch (Throwable t) {
                continue;
            }
            if (out == null || out.isEmpty()) continue;
            ins.removeIf(Ingredient::isEmpty);
            if (ins.isEmpty()) continue;
            if (unpacking(ins, out)) continue;
            Item o = out.getItem();
            boolean selfRef = false;
            for (Ingredient i : ins) for (ItemStack s : i.getItems()) if (s.is(o)) selfRef = true;
            if (selfRef) continue;
            p.computeIfAbsent(o, k -> new ArrayList<>()).add(ins);
        }
        producers = p;
        memo = new HashMap<>();
        source = rm;
        FlavorBuffs.LOG.info("Processing depth: {} craftable items indexed", p.size());
    }

    /** 1 block -> 9 items style recipes would make every storable drop look crafted; skip them. */
    private static boolean unpacking(List<Ingredient> ins, ItemStack out) {
        if (out.getCount() < 4) return false;
        Set<Item> distinct = new HashSet<>();
        for (Ingredient i : ins) for (ItemStack s : i.getItems()) distinct.add(s.getItem());
        return distinct.size() == 1 && distinct.iterator().next() instanceof BlockItem;
    }

    private static int depth(Item item, Set<Item> visiting) {
        Integer m = memo.get(item);
        if (m != null) return m;
        List<List<Ingredient>> rs = producers.get(item);
        if (rs == null) { memo.put(item, 0); return 0; }
        if (!visiting.add(item)) return 0; // a cycle: treat this route as raw
        int best = Integer.MAX_VALUE;
        for (List<Ingredient> ins : rs) {
            int deepest = 0;
            for (Ingredient in : ins) {
                int cheapest = Integer.MAX_VALUE;
                boolean counted = false;
                for (ItemStack s : in.getItems()) {
                    if (!foodish(s)) continue;
                    counted = true;
                    cheapest = Math.min(cheapest, depth(s.getItem(), visiting));
                }
                if (counted) deepest = Math.max(deepest, cheapest);
            }
            best = Math.min(best, 1 + deepest);
            if (best == 1) break;
        }
        visiting.remove(item);
        int d = Math.min(MAX, best);
        memo.put(item, d);
        return d;
    }

    /** Mob tier of a food: its own drop tier, else carried from the cheapest recipe's food ingredients (max of them). */
    static synchronized int source(Item item, Map<Item, Integer> drops, RecipeManager rm, RegistryAccess access) {
        if (producers == null || source != rm) build(rm, access);
        return sourceOf(item, drops, new HashMap<>(), new HashSet<>());
    }

    private static int sourceOf(Item item, Map<Item, Integer> drops, Map<Item, Integer> memoS, Set<Item> visiting) {
        Integer d = drops.get(item);
        // a drop that is also craftable (bread from wheat, dropped by some rare mob) is only as special as its easy route
        if (d != null && (producers.get(item) == null || d == 0)) return d;
        Integer m = memoS.get(item);
        if (m != null) return m;
        List<List<Ingredient>> rs = producers.get(item);
        if (rs == null || !visiting.add(item)) return d != null ? d : 0;
        int target = depth(item, new HashSet<>());
        int best = 0;
        for (List<Ingredient> ins : rs) {
            // only the routes as short as the food's depth (its real recipe), not every exotic alternative
            int deepest = 0, tier = 0;
            for (Ingredient in : ins) {
                int cheapestDepth = Integer.MAX_VALUE, cheapestTier = Integer.MAX_VALUE;
                boolean counted = false;
                for (ItemStack s : in.getItems()) {
                    if (!foodish(s)) continue;
                    counted = true;
                    cheapestDepth = Math.min(cheapestDepth, depth(s.getItem(), new HashSet<>()));
                    cheapestTier = Math.min(cheapestTier, sourceOf(s.getItem(), drops, memoS, visiting));
                }
                if (counted) { deepest = Math.max(deepest, cheapestDepth); tier = Math.max(tier, cheapestTier); }
            }
            if (1 + deepest <= target) best = Math.max(best, tier);
        }
        visiting.remove(item);
        if (d != null) best = Math.min(d, best);
        memoS.put(item, best);
        return best;
    }

    private static boolean foodish(ItemStack s) {
        if (s.has(DataComponents.FOOD)) return true;
        String path = BuiltInRegistries.ITEM.getKey(s.getItem()).getPath();
        if (FOODISH.matcher(path).find()) return true;
        return s.getTags().anyMatch(t -> t.location().getNamespace().equals("c")
                && t.location().getPath().matches("(crops|foods|grains|flours|doughs?|milks?|eggs|drinks)(/.*)?"));
    }
}
