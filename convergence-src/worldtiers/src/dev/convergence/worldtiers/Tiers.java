package dev.convergence.worldtiers;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.tags.TagKey;
import net.minecraft.util.GsonHelper;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.MobSpawnSettings;

/** What the data files say: data/<any>/worldtiers/{tiers,gates,guests,elites,patrols}/*.json, written by gen/modules/96b_world_tiers.py. */
record Tiers(List<Tier> list, Map<EntityType<?>, TierRules.Gate> gates, List<Guest> guests, Map<String, Kind> elites, Set<String> last, Map<EntityType<?>, TierRules.Patrol> patrols) {
    /** Read by worldgen threads as well, so it is swapped whole and never changed. */
    static volatile Tiers now = new Tiers(List.of(new Tier("", "", Set.of())), Map.of(), List.of(), Map.of(), Set.of(), Map.of());

    record Tier(String name, String line, Set<String> deeds) {}

    /** More of a mob in some biomes, or in one structure, from a tier on. The spawner entry is kept, because the game compares it by identity. */
    record Guest(ResourceLocation id, int tier, MobSpawnSettings.SpawnerData spawn, List<String> biomes, ResourceLocation structure, boolean sky,
                 EntityType<?> escort, int escorts, Set<ResourceLocation> noDrops) {
        boolean lives(Holder<Biome> biome) { return in(biome, biomes); }
    }

    /** An elite as its file says. from: which natural spawns may become one, and how often. hit is the damage of its own hits, sign is null or its display. */
    record Kind(String id, String name, EntityType<?> base, int tier, boolean trial, Map<EntityType<?>, Double> from, List<String> biomes, double health, float hit, double scale, SoundEvent notice,
                Map<EquipmentSlot, ItemStack> equipment, Sign sign, EntityType<?> guard, int guardCount, List<JsonObject> moves, ResourceKey<LootTable> loot) {
        boolean lives(Holder<Biome> biome) { return in(biome, biomes); }
    }

    /** Blocks that go along: one on the back, or a ring of several that turns. In blocks: size, height of its middle above the feet, behind: from the mob's middle to its own.
     *  turn: degrees it is tipped, for a block whose face is not on its side.
     *  These come from the model as it is drawn. The hitbox says little about it. shineOpen: it shines while open, else while closed, for elites come in the dark. */
    record Sign(BlockState closed, BlockState open, int ring, float[] size, float height, float behind, float turn, boolean shineOpen) {
        /** A block display draws nothing for a banner and other blocks without a model of their own, but their items are drawn. */
        boolean item() { return !closed.isAir() && closed.getRenderShape() == net.minecraft.world.level.block.RenderShape.INVISIBLE; }

        static Sign of(JsonObject o) {
            var a = GsonHelper.getAsJsonArray(o, "size");
            return new Sign(known(BuiltInRegistries.BLOCK, GsonHelper.getAsString(o, "closed")).defaultBlockState(), known(BuiltInRegistries.BLOCK, GsonHelper.getAsString(o, "open")).defaultBlockState(), GsonHelper.getAsInt(o, "ring", 0),
                    new float[]{a.get(0).getAsFloat(), a.get(1).getAsFloat(), a.get(2).getAsFloat()}, GsonHelper.getAsFloat(o, "height"), GsonHelper.getAsFloat(o, "behind"), GsonHelper.getAsFloat(o, "turn", 0), GsonHelper.getAsString(o, "shine", "open").equals("open"));
        }
    }

    private static boolean in(Holder<Biome> biome, List<String> biomes) {
        for (String b : biomes)
            if (b.startsWith("#") ? biome.is(TagKey.create(Registries.BIOME, ResourceLocation.parse(b.substring(1)))) : biome.is(ResourceLocation.parse(b))) return true;
        return false;
    }

    List<Set<String>> deeds() { return list.stream().map(Tier::deeds).toList(); }

    Tier get(int n) { return list.get(Math.max(0, Math.min(n, list.size() - 1))); }

    /** "kill:mod:mob" or "advancement:mod:name" in words. */
    static Component words(String deed) {
        String id = deed.substring(deed.indexOf(':') + 1);
        if (deed.startsWith("kill:")) return BuiltInRegistries.ENTITY_TYPE.getOptional(ResourceLocation.parse(id)).map(EntityType::getDescription).orElse(Component.literal(id));
        return Component.literal(id);
    }

    static void load(ResourceManager files) {
        Map<Integer, Tier> tiers = new TreeMap<>();
        Map<EntityType<?>, TierRules.Gate> gates = new HashMap<>();
        List<Guest> guests = new ArrayList<>();
        Map<String, Kind> elites = new TreeMap<>();
        Set<String> last = new LinkedHashSet<>();
        Map<EntityType<?>, TierRules.Patrol> patrols = new HashMap<>();
        for (var e : new TreeMap<>(files.listResources("worldtiers", p -> p.getPath().endsWith(".json"))).entrySet()) {
            String path = e.getKey().getPath().substring("worldtiers/".length());
            try (var in = e.getValue().openAsReader()) {
                JsonObject o = JsonParser.parseReader(in).getAsJsonObject();
                if (path.startsWith("tiers/")) tiers.put(GsonHelper.getAsInt(o, "tier"), tier(o, last));
                else if (path.startsWith("gates/")) gates(o, gates);
                else if (path.startsWith("patrols/")) patrol(o, patrols);
                else if (path.startsWith("elites/")) { var k = elite(path.substring("elites/".length(), path.length() - 5), o); elites.put(k.id(), k); }
                else if (path.startsWith("guests/")) guests.add(guest(e.getKey().withPath(path.substring("guests/".length(), path.length() - 5)), o));
            } catch (Exception x) {
                WorldTiers.LOG.error("World tiers: {} is left out: {}", e.getKey(), x.toString());
            }
        }
        List<Tier> list = new ArrayList<>();
        list.add(tiers.getOrDefault(0, new Tier("", "", Set.of())));
        while (tiers.containsKey(list.size())) list.add(tiers.get(list.size()));
        if (list.size() < tiers.size()) WorldTiers.LOG.error("World tiers: tier {} is missing, so the tiers above it are out of reach", list.size());
        now = new Tiers(List.copyOf(list), Collections.unmodifiableMap(gates), List.copyOf(guests), Collections.unmodifiableMap(elites), Set.copyOf(last), Map.copyOf(patrols));
        WorldTiers.LOG.info("World tiers: {} tiers, {} mobs held to a rule, {} groups of new mobs, {} elites, {} mobs of patrols", list.size(), gates.size(), guests.size(), elites.size(), patrols.size());
    }

    private static Tier tier(JsonObject o, Set<String> last) {
        Set<String> deeds = new LinkedHashSet<>();
        for (JsonElement d : GsonHelper.getAsJsonArray(o, "deeds", new com.google.gson.JsonArray()))
            d.getAsJsonObject().entrySet().forEach(k -> {
                if (k.getKey().equals("last")) return;
                if (!k.getKey().equals("kill") && !k.getKey().equals("advancement")) throw new IllegalArgumentException("unknown deed " + k.getKey());
                if (k.getKey().equals("kill")) mob(k.getValue().getAsString());
                deeds.add(k.getKey() + ":" + k.getValue().getAsString());
                if (GsonHelper.getAsBoolean(d.getAsJsonObject(), "last", false)) last.add(k.getKey() + ":" + k.getValue().getAsString());
            });
        return new Tier(GsonHelper.getAsString(o, "name"), GsonHelper.getAsString(o, "line", ""), Collections.unmodifiableSet(deeds));
    }

    private static void gates(JsonObject o, Map<EntityType<?>, TierRules.Gate> out) {
        var gate = new TierRules.Gate(GsonHelper.getAsInt(o, "min_tier", 0), GsonHelper.getAsInt(o, "max_block_light", 15), GsonHelper.getAsBoolean(o, "vanilla_rule", false));
        for (JsonElement id : GsonHelper.getAsJsonArray(o, "entities")) {
            try {
                if (out.put(mob(id.getAsString()), gate) != null) WorldTiers.LOG.warn("World tiers: {} has two gates, the later file counts", id.getAsString());
            } catch (IllegalArgumentException x) {
                WorldTiers.LOG.warn("World tiers: {}", x.getMessage());  // the mod was removed: the other mobs of the file still count
            }
        }
    }

    private static void patrol(JsonObject o, Map<EntityType<?>, TierRules.Patrol> out) {
        List<Double> share = new ArrayList<>();
        GsonHelper.getAsJsonArray(o, "share").forEach(s -> share.add(s.getAsDouble()));
        var patrol = new TierRules.Patrol(GsonHelper.getAsInt(o, "first_day"), List.copyOf(share));
        for (JsonElement id : GsonHelper.getAsJsonArray(o, "entities")) out.put(mob(id.getAsString()), patrol);
    }

    private static Guest guest(ResourceLocation id, JsonObject o) {
        List<String> biomes = new ArrayList<>();
        GsonHelper.getAsJsonArray(o, "biomes").forEach(b -> biomes.add(b.getAsString()));
        Set<ResourceLocation> none = new LinkedHashSet<>();
        GsonHelper.getAsJsonArray(o, "no_drops", new com.google.gson.JsonArray()).forEach(i -> none.add(ResourceLocation.parse(i.getAsString())));
        JsonObject escort = GsonHelper.getAsJsonObject(o, "escort", new JsonObject());
        var spawn = new MobSpawnSettings.SpawnerData(mob(GsonHelper.getAsString(o, "entity")), GsonHelper.getAsInt(o, "weight"), GsonHelper.getAsInt(o, "min", 1), GsonHelper.getAsInt(o, "max", 1));
        return new Guest(id, GsonHelper.getAsInt(o, "min_tier"), spawn, List.copyOf(biomes), o.has("structure") ? ResourceLocation.parse(GsonHelper.getAsString(o, "structure")) : null,
                GsonHelper.getAsBoolean(o, "sky", false), escort.has("entity") ? mob(GsonHelper.getAsString(escort, "entity")) : null, GsonHelper.getAsInt(escort, "count", 0), Set.copyOf(none));
    }

    private static Kind elite(String id, JsonObject o) {
        List<String> biomes = new ArrayList<>();
        GsonHelper.getAsJsonArray(o, "biomes").forEach(b -> biomes.add(b.getAsString()));
        Map<EquipmentSlot, ItemStack> wears = new java.util.EnumMap<>(EquipmentSlot.class);
        GsonHelper.getAsJsonObject(o, "equipment", new JsonObject()).entrySet().forEach(e -> wears.put(EquipmentSlot.byName(e.getKey()), new ItemStack(known(BuiltInRegistries.ITEM, e.getValue().getAsString()))));
        List<JsonObject> moves = new ArrayList<>();
        GsonHelper.getAsJsonArray(o, "moves").forEach(m -> { Moves.create(m.getAsJsonObject()); moves.add(m.getAsJsonObject()); });  // a mistake shows now and not in a fight
        EntityType<?> base = mob(GsonHelper.getAsString(o, "base"));
        Map<EntityType<?>, Double> from = new HashMap<>(Map.of(base, GsonHelper.getAsDouble(o, "chance")));
        GsonHelper.getAsJsonObject(o, "instead_of", new JsonObject()).entrySet().forEach(e -> from.put(mob(e.getKey()), e.getValue().getAsDouble()));
        JsonObject sign = GsonHelper.getAsJsonObject(o, "sign", null), guards = GsonHelper.getAsJsonObject(o, "guards", null);
        return new Kind(id, GsonHelper.getAsString(o, "name"), base, GsonHelper.getAsInt(o, "min_tier"), GsonHelper.getAsBoolean(o, "trial", false), Map.copyOf(from), List.copyOf(biomes),
                GsonHelper.getAsDouble(o, "health"), GsonHelper.getAsFloat(o, "hit"), GsonHelper.getAsDouble(o, "scale", 1), o.has("notice") ? known(BuiltInRegistries.SOUND_EVENT, GsonHelper.getAsString(o, "notice")) : null, wears,
                sign == null ? null : Sign.of(sign),
                guards == null ? null : mob(GsonHelper.getAsString(guards, "entity")), guards == null ? 0 : GsonHelper.getAsInt(guards, "count"), List.copyOf(moves),
                o.has("loot") ? ResourceKey.create(Registries.LOOT_TABLE, ResourceLocation.parse(GsonHelper.getAsString(o, "loot"))) : null);
    }

    private static <T> T known(net.minecraft.core.Registry<T> registry, String id) {
        return registry.getOptional(ResourceLocation.parse(id)).orElseThrow(() -> new IllegalArgumentException("nothing is called " + id));
    }

    private static EntityType<?> mob(String id) {
        return BuiltInRegistries.ENTITY_TYPE.getOptional(ResourceLocation.parse(id)).orElseThrow(() -> new IllegalArgumentException("no such mob: " + id));
    }
}
