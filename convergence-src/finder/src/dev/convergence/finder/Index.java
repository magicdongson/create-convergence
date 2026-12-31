package dev.convergence.finder;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import dev.emi.emi.api.EmiApi;
import dev.emi.emi.api.recipe.EmiRecipe;
import dev.emi.emi.api.stack.EmiIngredient;
import dev.emi.emi.api.stack.EmiStack;
import dev.emi.emi.registry.EmiStackList;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.function.Predicate;
import java.util.regex.Pattern;
import net.minecraft.client.Minecraft;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TieredItem;
import net.minecraft.world.item.crafting.Ingredient;
import net.neoforged.fml.ModList;

/** What each word of the search means. Made new whenever EMI reads its recipes; never changed after that. */
public final class Index {
    /** Exactly one stack: for items with many variants, such as scrolls, only the variant that really drops is meant. */
    private record Exact(Object key, DataComponentPatch components) { static Exact of(EmiStack s) { return new Exact(s.getKey(), s.getComponentChanges()); } }

    /** The items a word stands for. */
    public static final class Meant implements Predicate<EmiStack> {
        final Set<Object> items = new HashSet<>();
        final Set<Exact> exact = new HashSet<>();
        final Set<String> mods = new HashSet<>();
        Group quests;
        @Override public boolean test(EmiStack s) {
            return items.contains(s.getKey()) || !mods.isEmpty() && s.getId() != null && mods.contains(s.getId().getNamespace())
                || !exact.isEmpty() && exact.contains(Exact.of(s)) || quests != null && s.getKey() instanceof Item i && Quests.wants(i);
        }
        void add(Meant m) { items.addAll(m.items); exact.addAll(m.exact); mods.addAll(m.mods); if (m.quests != null) quests = m.quests; }
    }

    /** A block of categories.json. */
    static final class Group {
        String id, name, within;
        boolean category, ingredients, quests, rest;
        final List<String> words = new ArrayList<>();
        final List<Rule> rules = new ArrayList<>(), not = new ArrayList<>();
        final Meant meant = new Meant();
    }

    public final Map<Item, ItemStack> items = new LinkedHashMap<>();
    public final Map<String, Meant> terms = new HashMap<>();
    final Map<String, Group> groups = new LinkedHashMap<>();
    final Map<Item, Set<String>> madeBy = new IdentityHashMap<>(), usedBy = new IdentityHashMap<>();
    public final Map<Item, List<String>> tabs = new IdentityHashMap<>();
    private final Map<String, Meant> drops = new HashMap<>();
    private final Map<Item, Set<Item>> products = new IdentityHashMap<>();
    private final Set<Item> variants = new HashSet<>();
    private final Set<String> notByStart = new HashSet<>();

    // recipes that do not make a thing out of others
    private static final Pattern NO_CRAFT = Pattern.compile("emi_loot:.*|emi:(tag|fuel|composting|ingredient|anvil_repairing|grinding|info|world_interaction)|.*(trad|barter|info|worldgen|ores?$|enchant|disenchant|repair|recycl|salvag|uncraft|aspect|crushing|deconstruct|dismantl).*");
    private static final Pattern MATERIAL = Pattern.compile("c:(ingots|nuggets|plates|gems|dusts|rods|wires|gears|storage_blocks|raw_materials|ores|sheetmetals|sheetmetal_slabs|clusters|bars)/([a-z_]+)");

    private final Map<EmiStack, String> names = java.util.Collections.synchronizedMap(new IdentityHashMap<>());
    /** The name of a stack in plain words, with a space before each. */
    String name(EmiStack s) { return names.computeIfAbsent(s, x -> " " + Finder.plain(x.getName().getString())); }

    /** Terms in the order they are asked; null when the word means nothing here. */
    Predicate<EmiStack> find(String said, boolean last) {
        for (String w : List.of(said, one(said), said + "s")) if (terms.containsKey(w)) return terms.get(w);
        for (String start : List.of("made with ", "made from ", "made of ", "using ", "uses ")) if (said.startsWith(start)) return madeWith(said.substring(start.length()));
        for (String start : List.of("dropped by ", "drops from ", "drop from ", "loot from ", "loot of ")) if (said.startsWith(start)) return terms.get(said.substring(start.length()) + " drops");
        if (!last || said.length() < 4) return null;
        Meant sum = new Meant();  // a word that is still being typed
        terms.forEach((term, m) -> { if (term.startsWith(said) && term.indexOf(' ', said.length()) < 0 && !notByStart.contains(term)) sum.add(m); });
        return sum.items.isEmpty() && sum.exact.isEmpty() ? null : sum;
    }

    private static String one(String s) { return s.endsWith("ies") ? s.substring(0, s.length() - 3) + "y" : s.endsWith("ses") || s.endsWith("ches") || s.endsWith("shes") ? s.substring(0, s.length() - 2) : s.endsWith("s") && !s.endsWith("ss") ? s.substring(0, s.length() - 1) : s; }

    private Predicate<EmiStack> madeWith(String what) {
        Meant out = new Meant(), named = terms.get(what);
        for (var e : items.entrySet()) {
            String name = Finder.plain(e.getValue().getHoverName().getString());
            if (name.equals(what) || name.equals(one(what)) || named != null && named.items.contains(e.getKey()) && name.contains(one(what))) out.items.addAll(products.getOrDefault(e.getKey(), Set.of()));
        }
        return out.items.isEmpty() ? null : out;
    }

    boolean in(String group, Item i) { Group g = groups.get(group); if (g == null) throw new IllegalArgumentException("Finder has no group " + group + " yet"); return g.meant.items.contains(i); }
    boolean drops(String kind, Item i) { Meant m = drops.get(kind); return m != null && m.items.contains(i); }
    Set<String> recipeKinds(Map<Item, Set<String>> from, Item i) { return from.getOrDefault(i, Set.of()); }

    /** The categories of an item, for the tests and the list of the pack. */
    public List<String> categories(Item i) { return groups.values().stream().filter(g -> g.meant.items.contains(i) || g.quests && Quests.wants(i)).map(g -> (g.category ? "" : "~") + g.id).toList(); }

    void fill() throws java.io.IOException {
        for (EmiStack s : EmiStackList.stacks) if (s.getKey() instanceof Item i) { if (items.putIfAbsent(i, new ItemStack(i)) != null) variants.add(i); }
        for (var tab : BuiltInRegistries.CREATIVE_MODE_TAB) {
            String id = BuiltInRegistries.CREATIVE_MODE_TAB.getKey(tab).toString();
            if (id.matches("minecraft:(search|hotbar|inventory|op_blocks)")) continue;
            for (ItemStack s : List.copyOf(tab.getDisplayItems())) { var l = tabs.computeIfAbsent(s.getItem(), x -> new ArrayList<>()); if (!l.contains(id)) l.add(id); }
        }
        recipes();
        try (var in = Minecraft.getInstance().getResourceManager().getResourceOrThrow(ResourceLocation.fromNamespaceAndPath("finder", "categories.json")).openAsReader()) {
            for (JsonElement e : JsonParser.parseReader(in).getAsJsonObject().getAsJsonArray("groups")) group(e.getAsJsonObject());
        }
        for (Group g : groups.values()) for (String w : g.words) term(w, g.meant, false);
        materials();
        ingredients();
        for (var m : ModList.get().getMods()) for (String name : List.of(m.getDisplayName(), m.getModId())) {
            String t = Finder.plain(name);
            if (t.length() < 3) continue;
            term(t, new Meant(), true);
            terms.get(t).mods.add(m.getModId());
        }
        terms.keySet().removeIf(t -> t.isBlank());
    }

    private void term(String word, Meant m, boolean notByStart) {
        String t = Finder.plain(word);
        if (notByStart && !terms.containsKey(t)) this.notByStart.add(t); else if (!notByStart) this.notByStart.remove(t);
        terms.computeIfAbsent(t, x -> new Meant()).add(m);
    }

    private static Set<Item> itemsOf(Collection<? extends EmiIngredient> all) {
        Set<Item> out = new LinkedHashSet<>();
        for (EmiIngredient i : all) for (EmiStack s : i.getEmiStacks()) if (s.getKey() instanceof Item x) out.add(x);
        return out;
    }

    /** As itemsOf, but a place that takes many things ("any glass", "any flower") counts as its first one: else each colour of glass is an armor ingredient. */
    private static Set<Item> named(Collection<? extends EmiIngredient> all) {
        Set<Item> out = new LinkedHashSet<>();
        for (EmiIngredient i : all) { var one = itemsOf(List.of(i)); out.addAll(one.size() > 6 ? List.of(one.iterator().next()) : one); }
        return out;
    }

    private void recipes() {
        TagKey<EntityType<?>> bosses = TagKey.create(Registries.ENTITY_TYPE, ResourceLocation.parse("convergence:bosses")), common = TagKey.create(Registries.ENTITY_TYPE, ResourceLocation.parse("c:bosses"));
        for (EmiRecipe r : EmiApi.getRecipeManager().getRecipes()) {
            String kind = r.getCategory().getId().toString();
            if (kind.startsWith("emi_loot:")) { loot(r, kind, bosses, common); continue; }
            Set<Item> out = itemsOf(r.getOutputs()), in = itemsOf(r.getInputs());
            for (Item i : out) madeBy.computeIfAbsent(i, x -> new HashSet<>()).add(kind);
            for (Item i : in) usedBy.computeIfAbsent(i, x -> new HashSet<>()).add(kind);
            if (NO_CRAFT.matcher(kind).matches() || out.stream().anyMatch(in::contains)) continue;  // the last one: dyeing, trimming, repairing
            for (Item i : named(r.getInputs())) products.computeIfAbsent(i, x -> new HashSet<>()).addAll(out);
        }
    }

    private void loot(EmiRecipe r, String kind, TagKey<EntityType<?>> bosses, TagKey<EntityType<?>> common) {
        Meant m = new Meant();
        for (EmiStack s : r.getOutputs()) {
            if (s.getKey() instanceof Item i && !variants.contains(i)) m.items.add(i); else if (s.getKey() != null) { m.exact.add(Exact.of(s)); }
        }
        // for the categories an item counts whatever its variant is
        Meant wide = new Meant();
        wide.items.addAll(itemsOf(r.getOutputs()));
        String id = String.valueOf(r.getId());
        if (kind.contains("mob")) {
            EntityType<?> type = null;
            try { var f = r.getClass().getDeclaredField("type"); f.setAccessible(true); type = (EntityType<?>) f.get(r); } catch (ReflectiveOperationException ignored) {}
            if (type == null) return;
            drops.computeIfAbsent("mob", x -> new Meant()).add(wide);
            if (type.is(bosses) || type.is(common)) drops.computeIfAbsent("boss", x -> new Meant()).add(wide);
            source(type.getDescription().getString(), m);
        } else if (id.contains("worldtiers") || id.contains("ominous") || id.contains("reliquary")) {
            drops.computeIfAbsent("boss", x -> new Meant()).add(wide);
            drops.computeIfAbsent("mob", x -> new Meant()).add(wide);
            var name = Pattern.compile("emi_loot/gameplay_loot/(.+)|.*?([a-z_]+)[:/](.+)").matcher(id);
            if (name.matches()) for (String key : List.of("worldtiers:elites/" + id.replaceAll(".*/", ""))) {
                String title = Component.translatable("emi_loot.gameplay." + key).getString();
                if (!title.startsWith("emi_loot.")) source(title.replaceAll(" \\(.*", ""), m);
            }
        } else drops.computeIfAbsent("chest", x -> new Meant()).add(wide);
    }

    private void source(String mob, Meant m) {
        String n = Finder.plain(mob);
        for (String w : new LinkedHashSet<>(List.of(n, n.replaceFirst("^the ", "")))) { term(w, m, false); term(w + " drops", m, true); term(w + " loot", m, true); }
    }

    private void group(JsonObject o) {
        Group g = new Group();
        g.id = o.get("id").getAsString();
        g.name = o.has("name") ? o.get("name").getAsString() : g.id;
        g.category = o.has("name");
        g.within = o.has("within") ? o.get("within").getAsString() : null;
        g.ingredients = o.has("ingredients") && o.get("ingredients").getAsBoolean();
        g.quests = o.has("quests");
        g.rest = o.has("rest");
        g.words.add(g.name);
        for (JsonElement e : list(o, "words")) g.words.add(e.getAsString());
        for (JsonElement e : list(o, "rules")) g.rules.add(new Rule(e.getAsString()));
        g.rules.add(new Rule("#convergence:finder/" + g.id));  // for a datapack: what no rule can see
        for (JsonElement e : list(o, "not")) g.not.add(new Rule(e.getAsString()));
        g.not.add(new Rule("#convergence:finder/not_" + g.id));
        if (g.quests) g.meant.quests = g;
        groups.put(g.id, g);
        for (var e : items.entrySet()) {
            Item i = e.getKey();
            var t = new Rule.Thing(i, e.getValue(), BuiltInRegistries.ITEM.getKey(i).toString(), tabs.getOrDefault(i, List.of()), this);
            if (g.within != null && !in(g.within, i)) continue;
            if (g.rest ? groups.values().stream().noneMatch(x -> x.category && x.meant.items.contains(i)) : g.rules.stream().anyMatch(r -> r.is(t)) && g.not.stream().noneMatch(r -> r.is(t))) g.meant.items.add(i);
        }
    }

    private static JsonArray list(JsonObject o, String key) { return o.has(key) ? o.getAsJsonArray(key) : new JsonArray(); }

    /** "brass": what is brass by its tag, tools and armor mended with it, and Create's parts made from it. */
    private void materials() {
        Map<String, Set<Item>> of = new TreeMap<>();
        for (Item i : items.keySet()) i.builtInRegistryHolder().tags().forEach(t -> {
            var m = MATERIAL.matcher(t.location().toString());
            if (m.matches()) of.computeIfAbsent(m.group(2), x -> new LinkedHashSet<>()).add(i);
        });
        Map<Item, Set<String>> material = new IdentityHashMap<>();
        of.forEach((name, set) -> set.forEach(i -> material.computeIfAbsent(i, x -> new LinkedHashSet<>()).add(name)));
        for (Item i : items.keySet()) {
            Ingredient mend = null;
            try { mend = i instanceof TieredItem t ? t.getTier().getRepairIngredient() : i instanceof ArmorItem a ? a.getMaterial().value().repairIngredient().get() : null; } catch (Throwable ignored) {}
            if (mend != null) for (ItemStack s : mend.getItems()) for (String name : material.getOrDefault(s.getItem(), Set.of())) of.get(name).add(i);
        }
        Meant parts = new Meant();
        for (String id : List.of("create_components", "mechanical_components", "machinery")) if (groups.containsKey(id)) parts.add(groups.get(id).meant);
        for (var e : of.entrySet()) {
            Meant m = new Meant();
            m.items.addAll(e.getValue());
            for (Item i : List.copyOf(e.getValue())) for (Item made : products.getOrDefault(i, Set.of())) if (parts.items.contains(made)) m.items.add(made);
            term(e.getKey(), m, false);
        }
    }

    /** "armor ingredients": what goes into the recipes of armor and is no armor itself. */
    private void ingredients() {
        for (Group g : List.copyOf(groups.values())) {
            if (!g.ingredients) continue;
            Meant m = new Meant();
            products.forEach((in, out) -> { if (!g.meant.items.contains(in) && out.stream().anyMatch(g.meant.items::contains)) m.items.add(in); });
            for (String w : g.words) for (String end : List.of(" ingredients", " materials", " parts")) { term(one(Finder.plain(w)) + end, m, true); term(w + end, m, true); }
        }
    }
}
