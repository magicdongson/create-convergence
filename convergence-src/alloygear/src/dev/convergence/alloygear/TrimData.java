package dev.convergence.alloygear;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.RangedAttribute;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.common.PercentageAttribute;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Pattern;

/** alloygear_trims.json: armour tiers, effects and which trim material gives which effect. */
final class TrimData {
    static final DeferredRegister<Attribute> ATTRIBUTES = DeferredRegister.create(Registries.ATTRIBUTE, AlloyGear.MODID);

    record AttrPart(ResourceLocation attribute, AttributeModifier.Operation op, double base) {}

    static final class Effect {
        final String key, name;
        final List<AttrPart> attrs = new ArrayList<>();
        double custom; // base of this mod's own attribute, 0 = none
        double cap = Double.MAX_VALUE;
        DeferredHolder<Attribute, Attribute> holder;
        Effect(String key, String name) { this.key = key; this.name = name; }
    }

    static final Map<String, Effect> EFFECTS = new LinkedHashMap<>();
    /** trim material key -> effect key -> weight */
    static final Map<String, Map<String, Double>> MATERIALS = new HashMap<>();
    static final Map<String, Double> SLOT_WEIGHT = new HashMap<>();
    private static final List<Map.Entry<Pattern, Double>> TIER_ITEMS = new ArrayList<>();
    private static final Map<String, Double> TIER_MATERIALS = new HashMap<>();
    private static final Map<Item, Double> TIER_CACHE = new IdentityHashMap<>();
    static final Map<Item, Boolean> FALLBACK = new IdentityHashMap<>();
    private static String essentiaDefault = "spellward";
    private static double essentiaScale = 0.5;
    private static final Map<ResourceLocation, Optional<Holder<Attribute>>> OPTIONAL = new ConcurrentHashMap<>();

    static void load(JsonObject root) {
        root.getAsJsonObject("slot_weight").entrySet().forEach(e -> SLOT_WEIGHT.put(e.getKey(), e.getValue().getAsDouble()));
        JsonObject tiers = root.getAsJsonObject("tiers");
        for (JsonElement el : tiers.getAsJsonArray("items")) {
            JsonArray a = el.getAsJsonArray();
            TIER_ITEMS.add(Map.entry(Pattern.compile(a.get(0).getAsString()), a.get(1).getAsDouble()));
        }
        tiers.getAsJsonObject("materials").entrySet().forEach(e -> TIER_MATERIALS.put(e.getKey(), e.getValue().getAsDouble()));

        for (var e : root.getAsJsonObject("effects").entrySet()) {
            if (e.getKey().startsWith("_")) continue;
            JsonObject o = e.getValue().getAsJsonObject();
            Effect fx = new Effect(e.getKey(), o.get("name").getAsString());
            if (o.has("attrs")) for (JsonElement a : o.getAsJsonArray("attrs")) {
                JsonArray p = a.getAsJsonArray();
                fx.attrs.add(new AttrPart(ResourceLocation.parse(p.get(0).getAsString()), op(p.get(1).getAsString()), p.get(2).getAsDouble()));
            }
            if (o.has("custom")) {
                fx.custom = o.get("custom").getAsDouble();
                fx.cap = o.has("cap") ? o.get("cap").getAsDouble() : fx.custom * 2.5;
                boolean pct = o.has("percent") && o.get("percent").getAsBoolean();
                String desc = "attribute." + AlloyGear.MODID + ".trim." + fx.key;
                fx.holder = ATTRIBUTES.register("trim." + fx.key, () -> (pct ? new PercentageAttribute(desc, 0, 0, 10) : new RangedAttribute(desc, 0, 0, 1000)).setSyncable(true));
            }
            EFFECTS.put(fx.key, fx);
        }
        for (JsonElement el : root.getAsJsonArray("materials")) {
            JsonObject m = el.getAsJsonObject();
            Map<String, Double> fx = new LinkedHashMap<>();
            m.getAsJsonObject("effects").entrySet().forEach(e -> fx.put(e.getKey(), e.getValue().getAsDouble()));
            MATERIALS.put(m.get("key").getAsString(), fx);
        }
        JsonObject es = root.getAsJsonObject("essentia");
        essentiaScale = es.get("scale").getAsDouble();
        essentiaDefault = es.get("default").getAsString();
        Map<String, String> asp = new HashMap<>();
        es.getAsJsonObject("aspects").entrySet().forEach(e -> asp.put(e.getKey(), e.getValue().getAsString()));
        essentiaAspects = asp;
    }

    private static Map<String, String> essentiaAspects = Map.of();

    /** Effects of a trim material, or an empty map. */
    static Map<String, Double> effectsOf(ResourceLocation key) {
        Map<String, Double> m = MATERIALS.get(key.toString());
        if (m != null) return m;
        if (key.getNamespace().equals("thaumaturge") && key.getPath().startsWith("essentia_crystal/")) {
            String aspect = key.getPath().substring("essentia_crystal/".length());
            return Map.of(essentiaAspects.getOrDefault(aspect, essentiaDefault), essentiaScale);
        }
        return Map.of();
    }

    static AttributeModifier.Operation op(String s) {
        return switch (s) {
            case "add_multiplied_base" -> AttributeModifier.Operation.ADD_MULTIPLIED_BASE;
            case "add_multiplied_total" -> AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL;
            default -> AttributeModifier.Operation.ADD_VALUE;
        };
    }

    /** A vanilla or other mod's attribute, empty when that mod is absent. */
    static Optional<Holder<Attribute>> attribute(ResourceLocation id) {
        return OPTIONAL.computeIfAbsent(id, k -> BuiltInRegistries.ATTRIBUTE.getHolder(ResourceKey.create(Registries.ATTRIBUTE, k)).map(h -> (Holder<Attribute>) h));
    }

    static double slotWeight(EquipmentSlot slot) {
        return SLOT_WEIGHT.getOrDefault(slot.getName(), 0.25);
    }

    /** Armour tier multiplier of a piece: item regex, then armour material, then defence and toughness. */
    static double tier(Item item) {
        synchronized (TIER_CACHE) {
            Double t = TIER_CACHE.get(item);
            if (t != null) return t;
            String id = BuiltInRegistries.ITEM.getKey(item).toString();
            for (var e : TIER_ITEMS) if (e.getKey().matcher(id).find()) { t = e.getValue(); break; }
            if (t == null && item instanceof ArmorItem a) {
                String mat = a.getMaterial().unwrapKey().map(k -> k.location().toString()).orElse("");
                t = TIER_MATERIALS.get(mat);
                if (t == null) {
                    var am = a.getMaterial().value();
                    int def = 0;
                    for (ArmorItem.Type ty : new ArmorItem.Type[]{ArmorItem.Type.HELMET, ArmorItem.Type.CHESTPLATE, ArmorItem.Type.LEGGINGS, ArmorItem.Type.BOOTS})
                        def += am.getDefense(ty);
                    t = 0.5 + def / 20.0 + am.toughness() * 0.1;
                    FALLBACK.put(item, true);
                }
            }
            if (t == null) t = 1.0;
            t = Math.max(0.3, Math.min(2.5, t));
            TIER_CACHE.put(item, t);
            return t;
        }
    }

    private TrimData() {}
}
