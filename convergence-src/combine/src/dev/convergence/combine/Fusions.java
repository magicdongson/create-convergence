package dev.convergence.combine;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.io.IOException;
import java.io.InputStreamReader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/** Every combined item, read from combine_fusions.json. The recipes, the language file, the quests and the tables are made from the same file. */
public final class Fusions {
    /** One building block of an effect or ability with its numbers. */
    public record Move(String kind, JsonObject data) {
        public double num(String key, double or) { return data.has(key) ? data.get(key).getAsDouble() : or; }
        public int count(String key, int or) { return data.has(key) ? data.get(key).getAsInt() : or; }
        public String text(String key, String or) { return data.has(key) ? data.get(key).getAsString() : or; }
        public boolean swing() { return text("on", "hit").equals("swing"); }
        public boolean kill() { return text("on", "hit").equals("kill"); }
    }

    public record Weapon(String id, int step, String kind, double damage, double speed, double reach, int durability, ResourceLocation repair, int color,
                         List<List<ResourceLocation>> slots, List<Move> effects, Move ability, Move shooting) {}

    public record Curio(String id, int step, String slot, int color, List<List<ResourceLocation>> slots, String own, Map<ResourceLocation, Bonus> attributes, int lines) {}
    public record Bonus(double amount, String operation) {}

    public static final Map<String, Weapon> WEAPONS = new LinkedHashMap<>();
    public static final Map<String, Curio> CURIOS = new LinkedHashMap<>();

    static {
        try (var in = new InputStreamReader(Objects.requireNonNull(Fusions.class.getResourceAsStream("/combine_fusions.json")), StandardCharsets.UTF_8)) {
            JsonObject all = JsonParser.parseReader(in).getAsJsonObject();
            for (JsonElement e : all.getAsJsonArray("weapons")) weapon(e.getAsJsonObject());
            for (JsonElement e : all.getAsJsonArray("curios")) curio(e.getAsJsonObject());
        } catch (IOException x) { throw new UncheckedIOException(x); }
    }

    private static void weapon(JsonObject o) {
        List<Move> effects = new ArrayList<>();
        for (JsonElement e : o.getAsJsonArray("effects")) effects.add(move(e.getAsJsonObject()));
        Move shooting = o.has("bow") ? new Move("bow", o.getAsJsonObject("bow")) : o.has("gun") ? new Move("gun", o.getAsJsonObject("gun")) : null;
        String id = o.get("id").getAsString();
        WEAPONS.put(id, new Weapon(id, o.get("step").getAsInt(), o.get("kind").getAsString(), o.get("damage").getAsDouble(), o.get("speed").getAsDouble(), o.get("reach").getAsDouble(),
                o.get("durability").getAsInt(), ResourceLocation.parse(o.get("repair").getAsString()), color(o), slots(o), List.copyOf(effects), o.has("ability") ? move(o.getAsJsonObject("ability")) : null, shooting));
    }

    private static void curio(JsonObject o) {
        Map<ResourceLocation, Bonus> bonus = new LinkedHashMap<>();
        if (o.has("attributes")) for (var e : o.getAsJsonObject("attributes").entrySet()) {
            JsonArray a = e.getValue().getAsJsonArray();
            bonus.put(ResourceLocation.parse(e.getKey()), new Bonus(a.get(0).getAsDouble(), a.get(1).getAsString()));
        }
        String id = o.get("id").getAsString();
        CURIOS.put(id, new Curio(id, o.get("step").getAsInt(), o.get("slot").getAsString(), color(o), slots(o), o.get("own").getAsString(), bonus, o.getAsJsonArray("text").size()));
    }

    private static Move move(JsonObject o) { return new Move(o.get("do").getAsString(), o); }
    private static int color(JsonObject o) { return Integer.parseInt(o.get("color").getAsString(), 16); }
    private static List<List<ResourceLocation>> slots(JsonObject o) {
        List<List<ResourceLocation>> out = new ArrayList<>();
        for (JsonElement s : o.getAsJsonArray("slots")) {
            List<ResourceLocation> any = new ArrayList<>();
            for (JsonElement i : s.getAsJsonArray()) any.add(ResourceLocation.parse(i.getAsString()));
            out.add(List.copyOf(any));
        }
        return List.copyOf(out);
    }

    /** An item of any mod, or nothing when that mod is gone. */
    static ItemStack stack(ResourceLocation id) {
        Item i = BuiltInRegistries.ITEM.get(id);
        return i == Items.AIR ? ItemStack.EMPTY : new ItemStack(i);
    }
    /** The first choice of every slot: what an item from the creative menu is taken to be made of. */
    /** The parts that can fly as ghosts: only our own pictures, since a part of another mod may draw more than itself. */
    static List<ItemStack> blades(List<List<ResourceLocation>> slots) { return firstParts(slots).stream().filter(s -> s.getItem() instanceof Fused).toList(); }
    static List<ItemStack> firstParts(List<List<ResourceLocation>> slots) { return slots.stream().map(s -> stack(s.getFirst())).filter(s -> !s.isEmpty()).toList(); }

    private Fusions() {}
}
