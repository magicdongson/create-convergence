// SPDX-License-Identifier: GPL-3.0-only
package dev.convergence.mealtime;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.regex.Pattern;
import net.minecraft.client.Minecraft;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/** Which body an item gets. Food is told by rules from its name, its picture and the way it is eaten; assets/mealtime/food_forms.json names what the rules get wrong, and a resource pack may add to it.
 *  Everything else stays flat unless a resource pack brings assets/mealtime/voxel_items.json: the pack "Convergence Voxel Items" does. */
public final class Forms {
    /** most: how far it stands out to either side, in sixteenths of the picture. */
    public record Look(Shape.Form form, float most) {}
    private record Rule(Pattern match, Look look) {}
    private static final Look FLAT = new Look(null, 0);

    private static final Set<String>
        THIN = Set.of("slice", "slices", "steak", "cookie", "bacon", "fillet", "jerky", "leaf", "patty", "pizza", "toast", "toasts", "jam", "kelp", "cutlet", "cuts", "crust", "sliced", "half", "rings", "chop", "chops", "herbs", "fern"),
        MEAT = Set.of("meat", "beef", "porkchop", "chicken", "rabbit", "mutton", "cod", "salmon", "fish", "tentacle", "tentacles", "tail", "loin", "venison", "duck", "ham", "drumstick", "slab", "heart", "morsel", "strider", "roll", "bread", "sausage", "leg", "feather", "wing", "wings", "horn", "chunk");

    private static final Map<String, Look> NAMED = new HashMap<>();
    private static final List<Rule> VOXEL = new ArrayList<>();
    private static Pattern voxelFrom, notBlock;
    private static final Map<Item, Look> KNOWN = new IdentityHashMap<>(), ITEMS = new IdentityHashMap<>();

    static void load(ResourceManager m) {
        NAMED.clear(); VOXEL.clear(); voxelFrom = notBlock = null; KNOWN.clear(); ITEMS.clear();
        for (Resource r : m.getResourceStack(Mealtime.id("food_forms.json"))) read(r, j -> j.entrySet().forEach(e -> { if (!e.getKey().startsWith("_")) NAMED.put(e.getKey(), look(e.getValue().getAsString())); }));
        m.getResource(Mealtime.id("voxel_items.json")).ifPresent(r -> read(r, j -> {
            j.getAsJsonArray("forms").forEach(e -> { var o = e.getAsJsonObject(); VOXEL.add(new Rule(Pattern.compile(o.get("match").getAsString()), look(o.get("look").getAsString()))); });
            voxelFrom = Pattern.compile(j.get("mods").getAsString());
            if (j.has("blocks_except")) notBlock = Pattern.compile(j.get("blocks_except").getAsString());
        }));
    }
    private static void read(Resource r, java.util.function.Consumer<JsonObject> to) {
        try (var in = r.openAsReader()) { to.accept(JsonParser.parseReader(in).getAsJsonObject()); }
        catch (Exception x) { org.slf4j.LoggerFactory.getLogger("mealtime").error("Cannot read a list of forms from " + r.sourcePackId(), x); }
    }
    /** "step 1.5", "bowl", "flat" */
    private static Look look(String s) {
        String[] p = s.toLowerCase(Locale.ROOT).split(" ");
        return p[0].equals("flat") ? FLAT : new Look(Shape.Form.valueOf(p[0].toUpperCase(Locale.ROOT)), p.length > 1 ? Float.parseFloat(p[1]) : 3);
    }

    /** The body of a food, or null if it stays flat. */
    static Look food(ItemStack s, Food f) {
        Look l = KNOWN.get(s.getItem());
        if (l == null) KNOWN.put(s.getItem(), l = rule(s, f));
        return l.form == null ? null : l;
    }
    private static Look rule(ItemStack s, Food f) {
        Look named = NAMED.get(BuiltInRegistries.ITEM.getKey(s.getItem()).toString());
        if (named != null) return named;
        Kind k = Kind.of(s);
        String box = BuiltInRegistries.ITEM.getKey(Kind.left(s)).getPath();
        String[] w = Kind.words(s);
        String last = w[w.length - 1];
        if (box.contains("bucket")) return of(Shape.Form.BUCKET);
        if (box.contains("bottle") || box.contains("jar") || k == Kind.GULP) return of(Shape.Form.BOTTLE);
        if (k == Kind.SIP) return of(box.contains("bowl") ? Shape.Form.BOWL : Shape.Form.CUP);
        if (box.contains("glass")) return of(Shape.Form.BOTTLE);
        if (k.dish()) return of(box.contains("plate") || !box.contains("bowl") && k == Kind.FORK || Kind.plate(s) ? Shape.Form.PLATE : Shape.Form.BOWL);
        if (k == Kind.SKEWER) return new Look(Shape.Form.STEP, 1.5F);
        for (String x : w) if (THIN.contains(x)) return new Look(Shape.Form.STEP, 1);
        if (last.equals("bread") || last.equals("baguette") || last.equals("loaf")) return of(Shape.Form.LOAF);
        if (MEAT.contains(last)) return new Look(Shape.Form.STEP, 1.5F);
        return f.lean() < 0.8F && f.share() > 0.2F ? of(Shape.Form.LUMP) : new Look(Shape.Form.STEP, 1.5F);
    }
    private static Look of(Shape.Form f) { return new Look(f, 8); }

    static boolean voxelPack() { return voxelFrom != null; }
    /** Whether the pack wants it drawn as its block, if that has a body. */
    static boolean block(Item i) {
        if (notBlock == null) return false;
        ResourceLocation id = BuiltInRegistries.ITEM.getKey(i);
        return voxelFrom.matcher(id.getNamespace()).matches() && !notBlock.matcher(id.toString()).find();
    }
    /** The body of anything else while the voxel pack is on, or null. */
    static Look voxel(Item i) {
        if (voxelFrom == null) return null;
        Look l = ITEMS.get(i);
        if (l == null) {
            ResourceLocation id = BuiltInRegistries.ITEM.getKey(i); l = FLAT;
            if (voxelFrom.matcher(id.getNamespace()).matches()) for (Rule r : VOXEL) if (r.match.matcher(id.toString()).find()) { l = r.look; break; }
            ITEMS.put(i, l);
        }
        return l.form == null ? null : l;
    }
    private Forms() {}
}
