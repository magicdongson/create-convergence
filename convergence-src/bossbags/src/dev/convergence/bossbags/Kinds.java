package dev.convergence.bossbags;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.tags.TagKey;
import net.minecraft.util.GsonHelper;
import net.minecraft.util.Mth;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.storage.loot.LootTable;

/** Which mobs are bosses. Every type in the tag bossbags:has_bag is one (it holds #c:bosses, so most boss mods need nothing), and every one with a file data/MOD/bossbags/MOB.json. */
final class Kinds extends SimpleJsonResourceReloadListener {
    static final TagKey<EntityType<?>> TAG = TagKey.create(Registries.ENTITY_TYPE, ResourceLocation.fromNamespaceAndPath(BossBags.ID, "has_bag"));

    /** How the shares of those who did not land the last blow are made. */
    enum Roll {
        /** What the game does at a death, once more: loot table, drops from code, then the changes of all other mods. */
        DEATH,
        /** Only the loot table. For bosses that give their loot some time after death. */
        TABLE,
        /** Iron's own handler with its separate tables for each player. */
        IRONS
    }

    /** loot: loot tables that everybody who fought gets on top. replaces: items the boss's own code hands out at its death, which then do not appear. */
    record Kind(ResourceLocation id, Component name, String look, int color, Roll roll, List<ResourceKey<LootTable>> loot, Set<ResourceLocation> replaces) {}

    private static Map<ResourceLocation, Kind> types = Map.of();
    private static java.util.Set<ResourceLocation> none = java.util.Set.of();
    /** Mobs that become a boss by a word in their own saved data, as the elites of worldtiers: key, value, kind. */
    private static Map<String, Map<String, Kind>> marked = Map.of();

    Kinds() { super(new Gson(), "bossbags"); }

    @Override protected void apply(Map<ResourceLocation, JsonElement> files, ResourceManager rm, ProfilerFiller profiler) {
        var t = new HashMap<ResourceLocation, Kind>();
        var no = new java.util.HashSet<ResourceLocation>();
        var m = new HashMap<String, Map<String, Kind>>();
        files.forEach((id, json) -> {
            try {
                var o = GsonHelper.convertToJsonObject(json, "boss");
                if (!GsonHelper.getAsBoolean(o, "bag", true)) { no.add(id); return; }
                Component name = o.has("name") ? Component.literal(GsonHelper.getAsString(o, "name")) : typeName(id);
                int color = o.has("color") ? Integer.parseInt(GsonHelper.getAsString(o, "color"), 16) : ownColor(id);
                Kind k = new Kind(id, name, GsonHelper.getAsString(o, "look", "plain"), color, Roll.valueOf(GsonHelper.getAsString(o, "roll", "death").toUpperCase(java.util.Locale.ROOT)),
                        ids(o, "loot").stream().map(x -> ResourceKey.create(Registries.LOOT_TABLE, x)).toList(), Set.copyOf(ids(o, "replaces")));
                if (o.has("mark")) {
                    var mark = GsonHelper.getAsJsonObject(o, "mark");
                    m.computeIfAbsent(GsonHelper.getAsString(mark, "key"), x -> new HashMap<>()).put(GsonHelper.getAsString(mark, "value"), k);
                } else t.put(id, k);
            } catch (RuntimeException x) { BossBags.LOG.error("Boss file {} is wrong: {}", id, x.toString()); }
        });
        types = t; none = no; marked = m;
        BossBags.LOG.info("{} bosses with a file of their own, {} by mark, {} without a bag", t.size(), m.values().stream().mapToInt(Map::size).sum(), no.size());
    }

    private static List<ResourceLocation> ids(JsonObject o, String field) { return o.has(field) ? GsonHelper.getAsJsonArray(o, field).asList().stream().map(x -> ResourceLocation.parse(x.getAsString())).toList() : List.of(); }

    private static Component typeName(ResourceLocation id) { return BuiltInRegistries.ENTITY_TYPE.getOptional(id).map(EntityType::getDescription).orElse(Component.literal(id.toString())); }

    /** A boss nobody described still gets a colour that is always the same. */
    private static int ownColor(ResourceLocation id) { return Mth.hsvToRgb((id.hashCode() & 0xFFFF) / 65536F, 0.45F, 0.8F) & 0xFFFFFF; }

    /** Null if it is no boss. */
    static Kind of(Entity e) {
        for (var key : marked.entrySet()) {
            String v = e.getPersistentData().getString(key.getKey());
            if (!v.isEmpty() && key.getValue().get(v) instanceof Kind k) return k;
        }
        ResourceLocation id = BuiltInRegistries.ENTITY_TYPE.getKey(e.getType());
        Kind k = types.get(id);
        if (k != null) return k;
        return !e.getType().is(TAG) || none.contains(id) ? null : new Kind(id, e.getType().getDescription(), "plain", ownColor(id), Roll.DEATH, List.of(), Set.of());
    }
}
