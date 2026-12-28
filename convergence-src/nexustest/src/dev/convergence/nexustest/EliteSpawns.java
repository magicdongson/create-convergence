package dev.convergence.nexustest;

import static dev.convergence.nexustest.Elites.*;
import static dev.convergence.nexustest.NexusTest.*;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.util.ArrayList;
import java.util.List;
import java.util.TreeMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.FileToIdConverter;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.stats.Stats;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.level.storage.ServerLevelData;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.event.EventHooks;

/** Every elite comes by itself: the game's own natural spawn of its base mob, in one of its biomes, at its tier, with the pack's settings. One tier below it never comes. */
final class EliteSpawns {
    private static final int TRIES = 3000;

    static void main() {
        BlockPos home = arena(), at = home.offset(40, 0, 0);
        srv(p -> {
            p.getStats().setValue(p, Stats.CUSTOM.get(Stats.PLAY_TIME), 100_000);
            p.serverLevel().setDefaultSpawnPos(at.offset(5000, 0, 0), 0);
        });
        command("gamerule doMobSpawning false");
        var all = server(p -> {
            var found = new TreeMap<String, JsonObject>();
            FileToIdConverter.json("worldtiers/elites").listMatchingResources(p.server.getResourceManager()).forEach((id, r) -> {
                try (var in = r.openAsReader()) { found.put(id.getPath().replaceAll(".*/|\\.json$", ""), JsonParser.parseReader(in).getAsJsonObject()); } catch (java.io.IOException x) { throw new java.io.UncheckedIOException(x); }
            });
            return found;
        });
        check("nine elites: " + all.keySet(), all.size() == 9);
        for (var e : all.entrySet()) one(e.getKey(), e.getValue(), at);
    }

    private static void one(String id, JsonObject o, BlockPos at) {
        String biome = server(p -> biome(p, o));
        String said = command("fillbiome " + at.getX() + " " + (at.getY() - 3) + " " + at.getZ() + " " + (at.getX() + 4) + " " + (at.getY() + 4) + " " + (at.getZ() + 4) + " " + biome);
        BlockPos pos = at.offset(2, 0, 2);
        int tier = o.get("min_tier").getAsInt();
        var from = new ArrayList<String>(o.has("instead_of") ? o.getAsJsonObject("instead_of").keySet() : List.of());
        from.add(o.get("base").getAsString());
        command("worldtiers set " + (tier - 1));
        String early = tries(id, from.getLast(), pos, 600);
        check(id + " does not come at tier " + (tier - 1), early == null);
        command("worldtiers set " + tier);
        for (String base : from) {
            String how = tries(id, base, pos, TRIES);
            check(id + " comes by itself at tier " + tier + " in " + biome + " as a spawn of " + base + ": " + how, how != null);
            if (how == null) log("  " + said + " / " + command("worldtiers elite " + id + " " + pos.getX() + " " + pos.getY() + " " + pos.getZ() + " check"));
        }
    }

    /** Natural spawns of this mob until one of them is the elite; null if none was. */
    private static String tries(String id, String base, BlockPos pos, int most) {
        // the pause after the last elite counts in game time
        srv(p -> { var time = (ServerLevelData) p.serverLevel().getLevelData(); time.setGameTime(time.getGameTime() + 20_000); });
        for (int done = 0; done < most; done += 100) {
            int start = done;
            int hit = server(p -> {
                var level = p.serverLevel();
                for (int i = 1; i <= 100; i++) {
                    if (!(BuiltInRegistries.ENTITY_TYPE.get(ResourceLocation.parse(base)).create(level) instanceof Mob m)) throw new IllegalStateException("no mob " + base);
                    m.moveTo(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, 0, 0);
                    EventHooks.finalizeMobSpawn(m, level, level.getCurrentDifficultyAt(pos), MobSpawnType.NATURAL, null);
                    if (m.isSpawnCancelled()) return start + i;  // another takes its place on the next tick
                    if (m.getPersistentData().getString("worldtiers:elite").equals(id)) { level.addFreshEntityWithPassengers(m); return start + i; }
                    m.discard();
                }
                return 0;
            });
            if (hit == 0) continue;
            Mob[] is = {null};
            boolean dressed = until(() -> server(p -> {
                is[0] = p.serverLevel().getEntitiesOfClass(Mob.class, new AABB(pos).inflate(12), x -> x.getPersistentData().getString("worldtiers:elite").equals(id)).stream().findFirst().orElse(null);
                return is[0] != null && is[0].getPersistentData().getBoolean("worldtiers:dressed");
            }), 4000);
            String how = dressed ? server(p -> is[0].getName().getString() + ", " + is[0].getMaxHealth() + " health, spawn " + hit) : null;
            srv(p -> p.serverLevel().getEntitiesOfClass(Mob.class, new AABB(pos).inflate(48)).forEach(Entity::discard));
            sleep(300);
            if (dressed) return how;
        }
        return null;
    }

    /** A biome it lives in that this world knows. */
    private static String biome(ServerPlayer p, JsonObject o) {
        var biomes = p.registryAccess().registryOrThrow(Registries.BIOME);
        for (var b : o.getAsJsonArray("biomes")) {
            String s = b.getAsString();
            if (s.startsWith("#")) {
                var tag = biomes.getTag(TagKey.create(Registries.BIOME, ResourceLocation.parse(s.substring(1))));
                if (tag.isPresent() && tag.get().size() > 0) return tag.get().get(0).unwrapKey().orElseThrow().location().toString();
            } else if (biomes.containsKey(ResourceKey.create(Registries.BIOME, ResourceLocation.parse(s)))) return s;
        }
        throw new IllegalStateException("no biome of " + o.get("name"));
    }
}
