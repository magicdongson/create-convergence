package dev.convergence.flavorbuffs;

import com.google.gson.JsonElement;
import com.mojang.serialization.JsonOps;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.RegistryOps;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.DefaultAttributes;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.MobSpawnSettings;
import net.minecraft.world.level.storage.loot.LootTable;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Where a food's meat comes from, as a tier: 0 common livestock, 1 uncommon or sturdy, 2 rare or dangerous beast, 3 boss.
 * The server works it out from what every mob drops (its loot table plus loot modifiers that add tables to it), how often
 * it spawns (summed biome spawn weights) and how tough it is (max health; bosses = #c:bosses or 150+ health), then carries
 * it through recipes (a stew of mammoth is a mammoth food). Clients get the finished map for tooltips.
 */
final class Sources {
    static final String[] LABELS = {"", "from an uncommon creature", "from a rare creature", "from a boss"};
    private static final TagKey<EntityType<?>> BOSSES = TagKey.create(Registries.ENTITY_TYPE, ResourceLocation.fromNamespaceAndPath("c", "bosses"));
    private static final Pattern ITEM = Pattern.compile("\"name\"\\s*:\\s*\"([a-z0-9_.-]+:[a-z0-9_/.-]+)\"");
    private static final Pattern TABLE = Pattern.compile("\"table\"\\s*:\\s*\"([^\"]+)\"");
    private static final Pattern ANY_ID = Pattern.compile("\"(?:item|name|id|result)\"\\s*:\\s*\"([a-z0-9_.-]+:[a-z0-9_/.-]+)\"");
    private static final Pattern ENTITY = Pattern.compile("\"predicate\"\\s*:\\s*\\{[^}]*\"type\"\\s*:\\s*\"([a-z0-9_.-]+:[a-z0-9_/.-]+)\"");
    private static final Pattern TARGET = Pattern.compile("\"loot_table_id\"\\s*:\\s*\"([^\"]+)\"");

    /** food item -> tier (only tiers above 0 are stored). Server: computed; client: received. */
    static volatile Map<Item, Integer> tiers = Map.of();

    /** food item -> steps to make it, 0 for raw. Empty until the server has sent it. */
    static volatile Map<Item, Integer> steps = Map.of();
    static volatile Depth.Result last;
    static volatile Map<Item, Integer> lastDrops = Map.of();

    static int of(Item item) {
        return tiers.getOrDefault(item, 0);
    }

    /** Steps to make a food, or -1 while unknown. */
    static int steps(Item item) {
        return steps.getOrDefault(item, -1);
    }

    private static final Pattern MEAT_TAG = Pattern.compile("(foods/)?(raw_|cooked_|safe_raw_)?(meats?|fish|fishes|fishes/.*|beef|pork|mutton|chicken|rabbit|venison|bacon|seafood|eggs?)(/.*)?");
    private static final Set<String> MEAT = Set.of(("meat beef steak pork porkchop ham bacon mutton lamb chicken rabbit venison duck turkey goose poultry flesh haunch leg legs drumstick wing wings "
            + "rib ribs tail fin fillet fillets cut cuts chop chops loin tentacle tentacles squid calamari octopus crab shrimp prawn lobster clam clams oyster mussel fish cod salmon bass tuna eel shark whale "
            + "egg eggs heart liver tongue frog snake lizard reptile turtle bushmeat dragon hoglin strider mammoth bear jerky sausage").split(" "));

    /** Does this come off an animal? Mobs also drop berries, bread and golden carrots; those say nothing about the mob. */
    @SuppressWarnings("deprecation")
    static boolean meaty(Item it) {
        if (it.builtInRegistryHolder().tags().anyMatch(t -> MEAT_TAG.matcher(t.location().getPath()).matches())) return true;
        for (String w : BuiltInRegistries.ITEM.getKey(it).getPath().split("[_/]")) if (MEAT.contains(w) || w.endsWith("fish")) return true;
        return false;
    }

    static void compute(MinecraftServer server) {
        long t0 = System.currentTimeMillis();
        var ops = RegistryOps.create(JsonOps.INSTANCE, server.registryAccess());
        Map<ResourceLocation, EntityType<?>> byTable = new HashMap<>();
        for (EntityType<?> type : BuiltInRegistries.ENTITY_TYPE) byTable.put(type.getDefaultLootTable().location(), type);

        // spawn weight per mob over every biome
        Map<EntityType<?>, Integer> weight = new HashMap<>();
        for (Biome b : server.registryAccess().registryOrThrow(Registries.BIOME)) {
            for (MobCategory c : MobCategory.values())
                for (MobSpawnSettings.SpawnerData d : b.getMobSettings().getMobs(c).unwrap())
                    weight.merge(d.type, d.getWeight().asInt(), Integer::sum);
        }

        // item -> best mob tier among the mobs that drop it
        Map<Item, Integer> dropTier = new HashMap<>();
        Map<EntityType<?>, Integer> mobTier = new HashMap<>();
        for (var e : byTable.entrySet()) {
            Set<Item> items = itemsIn(server, ops, ResourceKey.create(Registries.LOOT_TABLE, e.getKey()));
            if (items.isEmpty()) continue;
            int tier = mobTier.computeIfAbsent(e.getValue(), t -> tierOf(t, weight.getOrDefault(t, 0)));
            for (Item it : items) if (edible(it) && meaty(it)) dropTier.merge(it, tier, Math::min);
        }
        // loot modifiers that add a table to a mob's drops (how Lender's Delight boss meats drop in this pack): read the
        // modifier files themselves (data/<ns>/loot_modifiers/*.json), the manager holding them is not public
        try {
            var rm = server.getResourceManager();
            for (var res : rm.listResources("loot_modifiers", id -> id.getPath().endsWith(".json")).entrySet()) {
                String json;
                try (var in = res.getValue().open()) { json = new String(in.readAllBytes(), java.nio.charset.StandardCharsets.UTF_8); }
                // the mob: a loot_table_id condition, or an entity_properties predicate naming the type
                Matcher gm = TARGET.matcher(json), em = ENTITY.matcher(json);
                EntityType<?> type = gm.find() ? byTable.get(ResourceLocation.parse(gm.group(1)))
                        : em.find() ? BuiltInRegistries.ENTITY_TYPE.getOptional(ResourceLocation.parse(em.group(1))).orElse(null) : null;
                if (type == null) continue;
                ResourceLocation typeId = BuiltInRegistries.ENTITY_TYPE.getKey(type);
                int tier = mobTier.computeIfAbsent(type, t -> tierOf(t, weight.getOrDefault(t, 0)));
                Set<Item> added = new HashSet<>();
                Matcher tm = TABLE.matcher(json);
                while (tm.find()) added.addAll(itemsIn(server, ops, ResourceKey.create(Registries.LOOT_TABLE, ResourceLocation.parse(tm.group(1)))));
                Matcher im = ANY_ID.matcher(json);   // modifiers that add one item directly ("item": "mod:meat")
                while (im.find()) {
                    ResourceLocation id = ResourceLocation.tryParse(im.group(1));
                    if (id != null && !id.equals(typeId) && !id.equals(type.getDefaultLootTable().location()))
                        BuiltInRegistries.ITEM.getOptional(id).ifPresent(added::add);
                }
                // a modifier's drop is that mob's special loot: it takes the mob's tier unless a commoner mob drops it too
                for (Item it : added) if (edible(it) && meaty(it)) dropTier.merge(it, tier, Math::min);
            }
        } catch (Throwable ex) {
            FlavorBuffs.LOG.warn("Flavor sources: could not read loot modifiers ({})", ex.toString());
        }

        // carry through recipes for every food
        Set<Item> raw = new HashSet<>();
        for (Item it : BuiltInRegistries.ITEM) if (raw(it, dropTier)) raw.add(it);
        Depth.Result made = Depth.compute(server.getRecipeManager(), server.registryAccess(), raw);
        Map<Item, Integer> memo = new HashMap<>(), stepsOut = new HashMap<>();
        Map<Item, Integer> out = new HashMap<>();
        int[] hist = new int[4];
        for (Item it : BuiltInRegistries.ITEM) {
            if (!it.components().has(net.minecraft.core.component.DataComponents.FOOD)) continue;
            int t = Depth.source(it, dropTier, made, memo, new HashSet<>());
            stepsOut.put(it, made.of(it));
            hist[t]++;
            if (t > 0) out.put(it, t);
        }
        tiers = out;
        steps = stepsOut;
        last = made;
        lastDrops = dropTier;
        FlavorBuffs.LOG.info("Flavor sources: foods by mob tier common:{} uncommon:{} rare:{} boss:{} ({} mobs scored, {} ms)",
                hist[0], hist[1], hist[2], hist[3], mobTier.size(), System.currentTimeMillis() - t0);
    }

    /** Things you pick or cut off an animal stay raw, even when some recipe also gives them. */
    @SuppressWarnings("deprecation")
    private static boolean raw(Item it, Map<Item, Integer> drops) {
        if (it == net.minecraft.world.item.Items.ROTTEN_FLESH || it == net.minecraft.world.item.Items.SPIDER_EYE) return true;
        return it.builtInRegistryHolder().tags().anyMatch(t -> {
            String p = t.location().getPath();
            return t.location().getNamespace().equals("c") && (p.startsWith("crops/") || drops.containsKey(it) && p.matches("foods/(raw_.*|safe_raw_.*)"));
        });
    }

    private static boolean edible(Item it) {
        return it.components().has(net.minecraft.core.component.DataComponents.FOOD);
    }

    private static Set<Item> itemsIn(MinecraftServer server, RegistryOps<JsonElement> ops, ResourceKey<LootTable> key) {
        Set<Item> items = new HashSet<>();
        try {
            LootTable table = server.reloadableRegistries().getLootTable(key);
            if (table == LootTable.EMPTY) return items;
            String json = LootTable.DIRECT_CODEC.encodeStart(ops, table).result().map(JsonElement::toString).orElse("");
            Matcher m = ITEM.matcher(json);
            while (m.find()) {
                Item it = BuiltInRegistries.ITEM.get(ResourceLocation.parse(m.group(1)));
                if (it != null && it != net.minecraft.world.item.Items.AIR) items.add(it);
            }
        } catch (Throwable ignored) {
        }
        return items;
    }

    @SuppressWarnings("unchecked")
    private static int tierOf(EntityType<?> type, int spawnWeight) {
        double health = 0;
        try {
            if (DefaultAttributes.hasSupplier(type))
                health = DefaultAttributes.getSupplier((EntityType<? extends LivingEntity>) type).getBaseValue(Attributes.MAX_HEALTH);
        } catch (Throwable ignored) {
        }
        if (type.is(BOSSES) || health >= 150) return 3;
        if (health >= 40 || (spawnWeight > 0 && spawnWeight < 40 && health >= 20)) return 2;
        if (health >= 20 || (spawnWeight > 0 && spawnWeight < 120 && health >= 10)) return 1;
        return 0;
    }

    // ------------------------------------------------------------ client sync
    record Payload(Map<ResourceLocation, Integer> map) implements CustomPacketPayload {
        static final Type<Payload> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(FlavorBuffs.MODID, "sources"));
        static final StreamCodec<ByteBuf, Payload> CODEC = ByteBufCodecs.map(HashMap::new, ResourceLocation.STREAM_CODEC, ByteBufCodecs.VAR_INT)
                .map(Payload::new, p -> new HashMap<>(p.map()));

        @Override public Type<? extends CustomPacketPayload> type() { return TYPE; }
    }

    static Payload payload() {
        Map<ResourceLocation, Integer> m = new HashMap<>();
        steps.forEach((it, n) -> m.put(BuiltInRegistries.ITEM.getKey(it), n * 4 + of(it)));  // steps and mob tier in one number
        return new Payload(m);
    }

    static void receive(Payload p) {
        Map<Item, Integer> m = new HashMap<>(), n = new HashMap<>();
        p.map().forEach((id, t) -> BuiltInRegistries.ITEM.getOptional(id).ifPresent(it -> { m.put(it, t % 4); n.put(it, t / 4); }));
        tiers = m;
        steps = n;
    }
}
