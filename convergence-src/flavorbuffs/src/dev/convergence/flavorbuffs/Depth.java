package dev.convergence.flavorbuffs;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.mojang.serialization.JsonOps;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.RegistryOps;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Pattern;

/**
 * The work behind a food: every different thing you make on the way counts as one step, the food itself included.
 * Raw beef 0, sliced beef 1, a cooked slice 2, a burger of cooked slice, bread and cut cabbage 4 and more. Slicing, milling,
 * mixing, cooking and putting together all count, by hand or by machine. Only food-like ingredients count (a gold nugget
 * is no kitchen work). The shortest route wins, so an exotic alternative recipe cannot inflate a simple food.
 * The server works this out once and sends it to the players (Sources).
 */
final class Depth {
    static final int MAX = 9;
    private static final Pattern FOODISH = Pattern.compile(
            "(^|_)(dough|flour|batter|sauce|cream|butter|cheese|paste|mince|minced|patty|crust|syrup|sugar|salt|oil|spice|rice|noodles?|pasta|cuts?|slices?|sliced|fillets?|meat|broth|stock|wheat|milk|pie|cake|cheesecake|tart|pizza|loaf|quiche|(soup|stew|roast|pie|ham|squash|turkey|salad|noodles?|roll|medley|chicken|platter|pudding|rice|aspic)_(block|feast))($|_)");
    /** Recipes that grow or swap things instead of preparing them. */
    private static final Pattern NOT_COOKING = Pattern.compile("cloche|insolat|botany|planter|harvest|farming|fertiliz|trad(e|ing)|ritual|spirit_trade|mineral|windmill|fuel|haunting|dye|ending|splashing");
    private static final Pattern RESULT = Pattern.compile("results?|outputs?|result_item|output_item|carrier_result");
    private static final Pattern NO_FOOD = Pattern.compile("type|category|group|container|carrier|tool|fluids?|fluid_.*|sound|soup_base|show_notification|experience|time|.*_time|heat.*");

    /** One way to make a thing: for each food-like ingredient the things that will do. */
    record Route(Item out, List<List<Item>> needs, String type) {}
    record Result(Map<Item, Set<Item>> steps, Map<Item, Route> route, Map<Item, List<Route>> routes, Map<String, Integer> unread) {
        int of(Item i) { return Math.min(MAX, steps.getOrDefault(i, Set.of()).size()); }
    }

    static Result compute(RecipeManager rm, RegistryAccess access, Set<Item> raw) {
        var ops = RegistryOps.create(JsonOps.INSTANCE, (HolderLookup.Provider) access);
        Map<Item, Boolean> foodish = new HashMap<>();
        Map<Item, List<Route>> routes = new HashMap<>();
        Map<String, Integer> unread = new java.util.TreeMap<>();
        for (RecipeHolder<?> h : rm.getRecipes()) {
            Recipe<?> r = h.value();
            String type = String.valueOf(BuiltInRegistries.RECIPE_SERIALIZER.getKey(r.getSerializer()));
            if (NOT_COOKING.matcher(type).find()) continue;
            Item out = null; int count = 1;
            List<List<Item>> ins = new ArrayList<>();
            try {
                if (r.isSpecial()) { /* read from its data below */ }
                ItemStack o = r.getResultItem(access);
                if (o != null && !o.isEmpty()) { out = o.getItem(); count = o.getCount(); }
                for (Ingredient i : r.getIngredients()) {
                    List<Item> l = new ArrayList<>();
                    for (ItemStack s : i.getItems()) l.add(s.getItem());
                    if (!l.isEmpty()) ins.add(l);
                }
            } catch (Throwable ignored) {
                ins.clear();
            }
            if (out != null && !foodish(out, foodish)) continue;
            if (out == null || ins.isEmpty()) {  // many machines keep their recipe to themselves: read its data instead
                try {
                    JsonElement j = Recipe.CODEC.encodeStart(ops, r).result().orElse(null);
                    if (j == null) { unread.merge(type, 1, Integer::sum); continue; }
                    if (out == null) for (var e : j.getAsJsonObject().entrySet())
                        if (RESULT.matcher(e.getKey()).matches() && out == null) out = first(e.getValue());
                    if (out == null || !foodish(out, foodish)) continue;
                    if (ins.isEmpty()) for (var e : j.getAsJsonObject().entrySet())
                        if (!RESULT.matcher(e.getKey()).matches() && !NO_FOOD.matcher(e.getKey()).matches()) needs(e.getValue(), ins);
                } catch (Throwable t) {
                    unread.merge(type, 1, Integer::sum);
                    continue;
                }
            }
            if (ins.isEmpty()) { unread.merge(type, 1, Integer::sum); continue; }
            Item made = out;
            if (raw.contains(made) || unpacking(type, ins, count) || ins.stream().anyMatch(l -> l.contains(made))) continue;
            List<List<Item>> needs = new ArrayList<>();
            for (List<Item> l : ins) {
                List<Item> f = l.stream().filter(i -> foodish(i, foodish)).distinct().toList();
                if (!f.isEmpty()) needs.add(f);
            }
            routes.computeIfAbsent(made, k -> new ArrayList<>()).add(new Route(made, needs, type));
        }
        servings(routes);
        routes.values().forEach(l -> l.replaceAll(x -> new Route(x.out, x.needs.stream().map(n -> obtainable(n, routes)).toList(), x.type)));
        // start from what no recipe makes, then let shorter and shorter routes spread until nothing improves
        Map<Item, Set<Item>> steps = new HashMap<>();
        Map<Item, Route> best = new HashMap<>();
        for (boolean rest = false; ; rest = true) {
            for (boolean changed = true; changed; ) {
                changed = false;
                for (var list : routes.values()) for (Route r : list) {
                    Set<Item> all = new LinkedHashSet<>();
                    boolean open = false;
                    for (List<Item> l : r.needs) {
                        Set<Item> least = null;
                        for (Item i : l) {
                            Set<Item> s = routes.containsKey(i) ? steps.get(i) : Set.of();
                            if (s != null && (least == null || s.size() < least.size())) least = s;
                        }
                        if (least == null) { open = true; break; }
                        all.addAll(least);
                    }
                    if (open || all.contains(r.out)) continue;
                    all.add(r.out);
                    Set<Item> now = steps.get(r.out);
                    if (now == null || all.size() < now.size()) { steps.put(r.out, all); best.put(r.out, r); changed = true; }
                }
            }
            if (rest) break;
            for (Item i : routes.keySet()) steps.putIfAbsent(i, Set.of());  // only made from each other: nobody starts there, so raw
        }
        FlavorBuffs.LOG.info("Food steps: {} foods and ingredients are made by a recipe", routes.size());
        return new Result(steps, best, routes, unread);
    }

    private static final Pattern WORKED = Pattern.compile("(^|_)(dough|flour|batter|sauce|butter|cheese|paste|patty|crust|syrup|noodles?|pasta|slices?|cuts?|minced?|cooked|bread|rice)($|_)");

    /** A dough or flour nobody can make (another mod's copy, turned off in this pack) must not pass for a raw ingredient. */
    private static List<Item> obtainable(List<Item> any, Map<Item, List<Route>> routes) {
        List<Item> l = any.stream().filter(i -> routes.containsKey(i) || !WORKED.matcher(BuiltInRegistries.ITEM.getKey(i).getPath()).find()).toList();
        return l.isEmpty() ? any : l;
    }

    private static final Pattern PREPARED = Pattern.compile("(^|_)(cooked|roast|roasted|fried|grilled|baked|smoked|soup|stew|sandwich|braised|steamed)($|_)");

    /** A slice cut from a placed pie or a bowl filled from a feast has no recipe: it follows the thing it is taken from. */
    private static void servings(Map<Item, List<Route>> routes) {
        for (Item i : BuiltInRegistries.ITEM) {
            if (!i.components().has(DataComponents.FOOD) || routes.containsKey(i)) continue;
            ResourceLocation id = BuiltInRegistries.ITEM.getKey(i);
            String p = id.getPath(), dish = p.replaceFirst("^(bowl|plate|slice|slices)_of_", "").replaceFirst("_(slice|rice)$", "");
            Item from = null;
            for (String n : new String[]{p + "_block", p + "_feast", dish + "_block", dish + "_feast", dish, "stuffed_" + dish + "_block"}) {
                Item f = n.equals(p) ? null : BuiltInRegistries.ITEM.getOptional(id.withPath(n)).orElse(null);
                if (f != null && routes.containsKey(f)) { from = f; break; }
            }
            if (from != null) routes.put(i, new ArrayList<>(List.of(new Route(i, List.of(List.of(from)), "serving"))));
            else if (PREPARED.matcher(p).find()) routes.put(i, new ArrayList<>(List.of(new Route(i, List.of(), "prepared"))));  // only found or traded, but not raw
        }
    }

    /** 1 block -> 9 items style recipes would make every storable drop look crafted; skip them. */
    private static boolean unpacking(String type, List<List<Item>> ins, int count) {
        return count >= 4 && type.startsWith("minecraft:crafting") && ins.size() == 1 && ins.get(0).size() == 1 && ins.get(0).get(0) instanceof BlockItem b
                && !b.components().has(DataComponents.FOOD);
    }

    /**
     * Mob tier of a food: its own drop tier, else the highest among the food ingredients of its shortest route. Something that
     * drops but is also easy to make is only as special as the easy way.
     */
    static int source(Item item, Map<Item, Integer> drops, Result r, Map<Item, Integer> memo, Set<Item> open) {
        Integer d = drops.get(item), m = memo.get(item);
        if (m != null) return m;
        Route way = r.route.get(item);
        if (way == null || !open.add(item)) return d != null ? d : 0;
        int tier = 0;
        for (List<Item> l : way.needs) {
            int least = 3;
            for (Item i : l) least = Math.min(least, source(i, drops, r, memo, open));
            tier = Math.max(tier, least);
        }
        open.remove(item);
        if (d != null) tier = Math.min(d, tier);
        memo.put(item, tier);
        return tier;
    }

    // ---- reading a recipe's own data
    private static Item first(JsonElement e) {
        if (e.isJsonArray()) { for (JsonElement x : e.getAsJsonArray()) { Item i = first(x); if (i != null) return i; } return null; }
        if (e.isJsonPrimitive()) return e.getAsJsonPrimitive().isString() ? item(e.getAsString()) : null;
        if (!e.isJsonObject()) return null;
        JsonObject o = e.getAsJsonObject();
        for (String k : new String[]{"id", "item", "result", "stack", "output"}) if (o.has(k)) { Item i = first(o.get(k)); if (i != null) return i; }
        return null;
    }

    private static void needs(JsonElement e, List<List<Item>> out) {
        if (e.isJsonArray()) {
            JsonArray a = e.getAsJsonArray();
            for (JsonElement x : a) {
                if (x.isJsonArray()) { List<Item> any = new ArrayList<>(); for (JsonElement y : x.getAsJsonArray()) any.addAll(any(y)); if (!any.isEmpty()) out.add(any); }
                else needs(x, out);
            }
            return;
        }
        List<Item> l = any(e);
        if (!l.isEmpty()) out.add(l);
        else if (e.isJsonObject()) for (var x : e.getAsJsonObject().entrySet())
            if (!NO_FOOD.matcher(x.getKey()).matches() && !x.getValue().isJsonPrimitive()) needs(x.getValue(), out);
    }

    private static List<Item> any(JsonElement e) {
        if (!e.isJsonObject()) return List.of();
        JsonObject o = e.getAsJsonObject();
        if (o.has("item") && o.get("item").isJsonPrimitive()) { Item i = item(o.get("item").getAsString()); return i == null ? List.of() : List.of(i); }
        if (o.has("tag") && o.get("tag").isJsonPrimitive()) {
            ResourceLocation id = ResourceLocation.tryParse(o.get("tag").getAsString());
            List<Item> l = new ArrayList<>();
            if (id != null) BuiltInRegistries.ITEM.getTagOrEmpty(TagKey.create(Registries.ITEM, id)).forEach(h -> l.add(h.value()));
            return l;
        }
        return List.of();
    }

    private static Item item(String s) {
        ResourceLocation id = ResourceLocation.tryParse(s);
        Item i = id == null ? null : BuiltInRegistries.ITEM.getOptional(id).orElse(null);
        return i == net.minecraft.world.item.Items.AIR ? null : i;
    }

    private static boolean foodish(Item i, Map<Item, Boolean> memo) {
        return memo.computeIfAbsent(i, Depth::foodish);
    }

    @SuppressWarnings("deprecation")
    static boolean foodish(Item i) {
        if (i.components().has(DataComponents.FOOD)) return true;
        String path = BuiltInRegistries.ITEM.getKey(i).getPath();
        if (path.equals("magma_cream")) return false;
        if (FOODISH.matcher(path).find()) return true;
        return i.builtInRegistryHolder().tags().anyMatch(t -> t.location().getNamespace().equals("c")
                && t.location().getPath().matches("(crops|foods|grains|flours|doughs?|milks?|eggs|drinks)(/.*)?"));
    }
}
