package dev.convergence.nexustest;

import static dev.convergence.nexustest.NexusTest.*;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;
import java.util.TreeSet;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.LevelSettings;
import net.minecraft.world.level.WorldDataConfiguration;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.levelgen.WorldOptions;
import net.minecraft.world.level.levelgen.presets.WorldPresets;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.tick.EntityTickEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/**
 * Throwback in the pack's world. Works with and without our changes, so both can be measured.
 * --part one or more with commas between them:
 *        survey[/chunks across]   normal world: share of its cave biomes, what lies in them, ores compared with the caves beside them
 *        ticks                    what its events cost when they run for every entity
 *        hands                    what zombies and skeletons hold
 *        loot                     its chests and those we add to, rolled many times
 *        rules                    recipes, tags, hidden items, life crystal, trades
 *        look                     pictures of the caves, the heart and the merged things
 */
final class TbWorld {
    private static final String TB = "throwback:";
    private static final List<String> CAVES = List.of("ice_cavern", "underground_desert", "underground_jungle");

    static void main() throws Exception {
        String[] part = System.getProperty("nexustest.part", "survey").split("/");
        boolean flat = false;
        for (String what : part[0].split(",")) {
            if (what.equals("look") || what.equals("survey")) { if (mc.player == null) normal(); } else if (!flat) { create(); flat = true; }
            try {
                switch (what) {
                    case "ticks" -> ticks();
                    case "hands" -> hands();
                    case "loot" -> loot();
                    case "rules" -> TbRules.main();
                    case "look" -> look();
                    default -> survey(part.length > 1 ? Integer.parseInt(part[1]) : 13);
                }
            } catch (RuntimeException x) { x.printStackTrace(); check(what + ": " + x, false); }
        }
    }

    static ResourceLocation id(String s) { return ResourceLocation.parse(s); }
    static String name(BlockState s) { return BuiltInRegistries.BLOCK.getKey(s.getBlock()).toString(); }

    static void normal() {
        run(() -> {
            GameRules r = new GameRules();
            r.getRule(GameRules.RULE_DOMOBSPAWNING).set(false, null);
            r.getRule(GameRules.RULE_DAYLIGHT).set(false, null);
            r.getRule(GameRules.RULE_WEATHER_CYCLE).set(false, null);
            mc.createWorldOpenFlows().createFreshLevel(WORLD, new LevelSettings(WORLD, GameType.SPECTATOR, false, Difficulty.PEACEFUL, true, r, WorldDataConfiguration.DEFAULT),
                    new WorldOptions(Long.getLong("nexustest.seed", 20261229L), true, false), a -> a.registryOrThrow(Registries.WORLD_PRESET).getHolderOrThrow(WorldPresets.NORMAL).value().createWorldDimensions(), mc.screen);
        });
        until(() -> { yes(); return mc.player != null; }, 900000);
        inWorld("normal world created");
        srv(p -> { p.setGameMode(GameType.SPECTATOR); p.serverLevel().setDayTime(6000); });
        run(() -> { mc.options.hideGui = true; mc.getToasts().clear(); });
    }

    private static String biome(ServerLevel l, int x, int y, int z) {
        return l.getChunkSource().getGenerator().getBiomeSource().getNoiseBiome(x >> 2, y >> 2, z >> 2, l.getChunkSource().randomState().sampler()).unwrapKey().map(k -> k.location().toString()).orElse("?");
    }
    private static String group(String biome) { return biome.startsWith(TB) ? biome.substring(TB.length()) : "other"; }

    /** Where each cave biome is, nearest first, without making land. */
    private static Map<String, List<BlockPos>> places() {
        Map<String, List<BlockPos>> out = new TreeMap<>(); Map<String, int[]> share = new TreeMap<>(); int[] ys = {-48, -24, 0, 24, 48};
        for (int x0 = -96; x0 < 96; x0 += 8) { int xs = x0; srv(p -> {   // 192 x 192 points, 64 blocks apart: 12 km across
            ServerLevel l = p.serverLevel();
            for (int i = xs; i < xs + 8; i++) for (int j = -96; j < 96; j++) for (int k = 0; k < ys.length; k++) {
                String b = biome(l, i * 64, ys[k], j * 64);
                if (!b.startsWith(TB)) continue;
                share.computeIfAbsent(b, x -> new int[ys.length])[k]++;
                out.computeIfAbsent(group(b), x -> new ArrayList<>()).add(new BlockPos(i * 64, ys[k], j * 64));
            }
        }); }
        log("biome source: " + server(p -> p.serverLevel().getChunkSource().getGenerator().getBiomeSource().getClass().getName()));
        share.forEach((b, n) -> { StringBuilder s = new StringBuilder(b + " share in % at y " + Arrays.toString(ys) + ":"); for (int v : n) s.append(String.format(Locale.ROOT, " %.2f", v * 100.0 / (192 * 192))); log(s.toString()); });
        for (String c : CAVES) check("cave biome " + c + " is in the world: " + out.getOrDefault(c, List.of()).size() + " of " + 192 * 192 * ys.length + " points", out.containsKey(c));
        out.values().forEach(v -> v.sort(Comparator.comparingDouble(a -> a.distSqr(BlockPos.ZERO))));
        return out;
    }

    private static final class Count { long solid[] = new long[2], cells; final Map<String, long[]> blocks = new TreeMap<>(); }

    private static void survey(int across) {
        var places = places();
        Map<String, Count> by = new TreeMap<>(); Map<String, Integer> chests = new TreeMap<>(), found = new TreeMap<>(), special = new TreeMap<>(); Map<String, TreeSet<String>> with = new TreeMap<>();
        List<ChunkPos> middles = new ArrayList<>(List.of(new ChunkPos(300, 300), new ChunkPos(-420, 260)));
        for (String c : CAVES) { BlockPos last = null; int n = 0; for (BlockPos b : places.getOrDefault(c, List.of())) if (n < 2 && (last == null || last.distSqr(b) > 1500 * 1500)) { middles.add(new ChunkPos(b)); last = b; n++; } }
        int total = 0; long t = System.currentTimeMillis();
        for (ChunkPos m : middles) for (int dx = -across / 2; dx <= across / 2; dx++) { int cx = m.x + dx; total += across; srv(p -> {
            ServerLevel l = p.serverLevel();
            for (int dz = -across / 2; dz <= across / 2; dz++) chunk(l, l.getChunk(cx, m.z + dz), by, chests, special, with);
        }); }
        log(total + " chunks in " + (System.currentTimeMillis() - t) / 1000 + " s");
        int all = total;
        special.forEach((k, v) -> log(String.format(Locale.ROOT, "made: %s %d, one in %.1f chunks", k, v, all / (double) v)));
        chests.forEach((k, v) -> log(String.format(Locale.ROOT, "container: %s %d, one in %.1f chunks", k, v, all / (double) v)));
        List<String> groups = new ArrayList<>(by.keySet());
        for (String g : groups) log("cells of " + g + ": " + by.get(g).cells + ", solid blocks above and below 0: " + Arrays.toString(by.get(g).solid));
        TreeSet<String> names = new TreeSet<>(); by.values().forEach(c -> names.addAll(c.blocks.keySet()));
        for (int band = 0; band < 2; band++) for (String n : names) {
            StringBuilder s = new StringBuilder("per 100000 " + (band == 0 ? "y 0-64 " : "y<0 ") + n + ":"); boolean any = false;
            for (String g : groups) { Count c = by.get(g); long v = c.blocks.getOrDefault(n, new long[2])[band]; any |= v > 0; s.append(String.format(Locale.ROOT, " %s %.2f", g, c.solid[band] == 0 ? 0 : v * 1e5 / c.solid[band])); }
            if (any) log(s.toString());
        }
        // an ore of the ordinary caves must also be in ours
        Count other = by.get("other");
        for (String c : CAVES) if (by.containsKey(c)) {
            List<String> lacks = new ArrayList<>();
            for (var e : other.blocks.entrySet()) if (e.getKey().contains("ore")) {
                Count m = by.get(c); long mine = 0; double expected = 0; long[] v = m.blocks.getOrDefault(e.getKey(), new long[2]);
                for (int b = 0; b < 2; b++) { mine += v[b]; expected += other.solid[b] == 0 ? 0 : e.getValue()[b] * (double) m.solid[b] / other.solid[b]; }
                if (expected >= 15 && mine < expected / 4) lacks.add(e.getKey() + " " + mine + " of " + Math.round(expected));
            }
            check(c + " lacks no ore of the caves beside it: " + lacks, lacks.isEmpty());
        }
    }

    private static void chunk(ServerLevel l, LevelChunk c, Map<String, Count> by, Map<String, Integer> chests, Map<String, Integer> special, Map<String, TreeSet<String>> with) {
        for (int s = 0; s < c.getSectionsCount(); s++) {
            int y0 = SectionPos.sectionToBlockCoord(c.getSectionYFromSectionIndex(s)); if (y0 >= 64) break;
            var sec = c.getSection(s); if (sec.hasOnlyAir()) continue;
            for (int qx = 0; qx < 4; qx++) for (int qy = 0; qy < 4; qy++) for (int qz = 0; qz < 4; qz++) {
                String b = sec.getNoiseBiome(qx, qy, qz).unwrapKey().map(k -> k.location().toString()).orElse("?");
                Count n = by.computeIfAbsent(group(b), k -> new Count()); n.cells++; int band = y0 < 0 ? 1 : 0;
                for (int i = 0; i < 64; i++) {
                    BlockState st = sec.getBlockState(qx * 4 + (i & 3), qy * 4 + (i >> 2 & 3), qz * 4 + (i >> 4));
                    if (st.isAir() || !st.getFluidState().isEmpty()) continue;
                    n.solid[band]++;
                    String id = NAMES.computeIfAbsent(st, TbWorld::name);
                    if (id.startsWith(TB) || ORE.computeIfAbsent(id, k -> k.contains("_ore") || k.contains("ore_") || k.contains("crystal") || k.contains("inducer") || k.contains("dacite") || k.contains("gabbro") || k.contains("mahogany") || k.endsWith("_ruby"))) n.blocks.computeIfAbsent(id, k -> new long[2])[band]++;
                    if (id.equals(TB + "life_crystal")) special.merge("life crystal in " + group(b), 1, Integer::sum);
                }
            }
        }
        for (var e : c.getBlockEntities().entrySet()) {
            var tag = e.getValue().saveWithFullMetadata(l.registryAccess());
            String table = tag.getString("LootTable"); if (table.isEmpty()) for (String k : tag.getAllKeys()) if (k.toLowerCase(Locale.ROOT).contains("table")) table = tag.getString(k);
            if (table.startsWith(TB)) chests.merge(table, 1, Integer::sum); else if (!table.isEmpty()) chests.merge("(any other)", 1, Integer::sum);
        }
    }
    private static final Map<BlockState, String> NAMES = new HashMap<>();
    private static final Map<String, Boolean> ORE = new HashMap<>();

    // ---- ticks ----
    private static final String[] EVENTS = {"EnchantedSwordUsingMobs", "LavaSharkFireProt", "ManaRegenProcedure", "SavageSuprise", "TreasureBagsGlow", "TribalSetBonus", "WormPhaseNoCollision"};
    private static volatile List<Long> times; private static long began;

    private static void ticks() throws Exception {
        srv(p -> { p.setGameMode(GameType.SPECTATOR); p.server.setDifficulty(Difficulty.HARD, true); p.serverLevel().setDayTime(18000); });
        BlockPos at = server(p -> p.blockPosition());
        int made = server(p -> {
            ServerLevel l = p.serverLevel(); int n = 0; EntityType<?>[] mobs = {EntityType.ZOMBIE, EntityType.SKELETON, EntityType.COW, EntityType.SPIDER};
            for (int i = 0; i < 400; i++) { Entity e = mobs[i % 4].create(l); e.moveTo(at.getX() - 20 + i % 40, at.getY(), at.getZ() - 20 + i / 10, 0, 0); if (e instanceof Mob m) { m.setNoAi(true); m.setPersistenceRequired(); } if (l.addFreshEntity(e)) n++; }
            for (int i = 0; i < 600; i++) { ItemStack s = new ItemStack(net.minecraft.world.item.Items.STONE); s.set(net.minecraft.core.component.DataComponents.CUSTOM_NAME, net.minecraft.network.chat.Component.literal("n" + i)); ItemEntity e = new ItemEntity(l, at.getX() - 20 + i % 40, at.getY() + .5, at.getZ() - 20 + i / 15, s); e.setUnlimitedLifetime(); if (l.addFreshEntity(e)) n++; }
            return n;
        });
        check(made + " entities stand", made == 1000);
        NeoForge.EVENT_BUS.addListener(EventPriority.HIGHEST, false, ServerTickEvent.Pre.class, e -> began = System.nanoTime());
        NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST, false, ServerTickEvent.Post.class, e -> { var l = times; if (l != null) l.add(System.nanoTime() - began); });
        sleep(20000);
        List<Long> got = new ArrayList<>(); times = got; sleep(40000); times = null;
        List<Long> sorted = new ArrayList<>(got); sorted.sort(null);
        log(String.format(Locale.ROOT, "server tick with 1000 entities: median %.2f ms, mean %.2f ms over %d ticks", sorted.get(sorted.size() / 2) / 1e6, sorted.stream().mapToLong(x -> x).average().orElse(0) / 1e6, sorted.size()));
        double sum = 0;
        for (String n : EVENTS) {
            Class<?> c = null; for (String q : new String[]{n + "Procedure", n}) try { c = Class.forName("net.mcreator.throwback.procedures." + q); break; } catch (ClassNotFoundException x) { }
            if (c == null) { check("event class " + n, false); continue; }
            MethodHandle h = MethodHandles.lookup().unreflect(c.getMethod("onEntityTick", EntityTickEvent.Pre.class)).asType(java.lang.invoke.MethodType.methodType(void.class, EntityTickEvent.Pre.class));
            double ns = server(p -> {
                List<EntityTickEvent.Pre> all = new ArrayList<>(); for (Entity e : p.serverLevel().getAllEntities()) if (!(e instanceof net.minecraft.world.entity.player.Player)) all.add(new EntityTickEvent.Pre(e));
                long best = Long.MAX_VALUE; try { for (int r = 0; r < 60; r++) { long t = System.nanoTime(); for (var e : all) h.invokeExact(e); best = Math.min(best, System.nanoTime() - t); } } catch (Throwable x) { throw new RuntimeException(x); }
                return best / (double) all.size();
            });
            sum += ns; log(String.format(Locale.ROOT, "%s: %.0f ns per entity and tick", n, ns));
        }
        log(String.format(Locale.ROOT, "all seven: %.0f ns per entity, %.3f ms a tick for 1000 entities", sum, sum / 1000));
        int saved = server(p -> { int n = 0; for (Entity e : p.serverLevel().getAllEntities()) if (!(e instanceof net.minecraft.world.entity.player.Player) && e.saveWithoutId(new net.minecraft.nbt.CompoundTag()).toString().contains("throwback:player_variables")) n++; return n; });
        log("entities that carry a player's mana data in the save: " + saved);
        clear();
        if (loaded("throwbackfit")) { check("only players carry mana data: " + saved, saved == 0); check(String.format(Locale.ROOT, "events cost under 0.25 ms for 1000 entities: %.3f", sum / 1000), sum < 250); }
    }
    private static void clear() { srv(p -> { List<Entity> all = new ArrayList<>(); p.serverLevel().getAllEntities().forEach(all::add); for (Entity e : all) if (!(e instanceof net.minecraft.world.entity.player.Player)) e.discard(); }); }
    static boolean loaded(String mod) { return net.neoforged.fml.ModList.get().isLoaded(mod); }

    // ---- hands ----
    private static void hands() {
        srv(p -> { p.setGameMode(GameType.SPECTATOR); p.server.setDifficulty(Difficulty.NORMAL, true); });
        for (EntityType<?> t : List.of(EntityType.ZOMBIE, EntityType.SKELETON, EntityType.STRAY, EntityType.WITHER_SKELETON)) {
            Map<String, Integer> held = server(p -> {
                Map<String, Integer> n = new TreeMap<>(); ServerLevel l = p.serverLevel();
                for (int i = 0; i < 4000; i++) { Mob m = (Mob) t.create(l); m.moveTo(p.getX(), p.getY(), p.getZ()); m.finalizeSpawn(l, l.getCurrentDifficultyAt(m.blockPosition()), MobSpawnType.NATURAL, null); l.addFreshEntity(m); n.merge(BuiltInRegistries.ITEM.getKey(m.getMainHandItem().getItem()).toString(), 1, Integer::sum); m.discard(); }
                return n;
            });
            log(t + " of 4000 hold " + held);
            int theirs = held.entrySet().stream().filter(e -> e.getKey().startsWith(TB)).mapToInt(Map.Entry::getValue).sum();
            check(String.format(Locale.ROOT, "%s: Throwback's weapons in %.2f%% of the hands", t.toShortString(), theirs / 40.0), theirs <= 80);
        }
        // loading a chunk again must not hand out new weapons
        int changed = server(p -> { ServerLevel l = p.serverLevel(); int n = 0; for (int i = 0; i < 2000; i++) { Mob m = (Mob) EntityType.SKELETON.create(l); m.setItemSlot(net.minecraft.world.entity.EquipmentSlot.MAINHAND, new ItemStack(net.minecraft.world.item.Items.BOW)); m.moveTo(p.getX(), p.getY(), p.getZ()); NeoForge.EVENT_BUS.post(new net.neoforged.neoforge.event.entity.EntityJoinLevelEvent(m, l, true)); if (!m.getMainHandItem().is(net.minecraft.world.item.Items.BOW)) n++; } return n; });
        check("a skeleton with a bow keeps it when its chunk loads: " + changed + " of 2000 changed", changed == 0);
    }

    // ---- loot ----
    static Map<String, Double> roll(String table, int times) {
        return server(p -> {
            LootTable t = p.server.reloadableRegistries().getLootTable(ResourceKey.create(Registries.LOOT_TABLE, id(table))); Map<String, Double> n = new TreeMap<>();
            for (int i = 0; i < times; i++) for (ItemStack s : t.getRandomItems(new LootParams.Builder(p.serverLevel()).withParameter(LootContextParams.ORIGIN, Vec3.atCenterOf(p.blockPosition())).create(LootContextParamSets.CHEST))) n.merge(BuiltInRegistries.ITEM.getKey(s.getItem()).toString(), s.getCount() / (double) times, Double::sum);
            return n;
        });
    }
    private static void loot() {
        for (String t : (System.getProperty("nexustest.tables", "throwback:chests/surface_chest,throwback:chests/underground_chest,throwback:chests/desert_cavern_cabin,throwback:chests/ice_cavern_cabin,throwback:chests/jungle_chest,"
                + "minecraft:chests/nether_bridge,minecraft:chests/bastion_other,minecraft:chests/simple_dungeon,minecraft:chests/abandoned_mineshaft,minecraft:chests/desert_pyramid,minecraft:chests/jungle_temple,minecraft:chests/igloo_chest,minecraft:chests/shipwreck_supply,minecraft:chests/shipwreck_treasure,minecraft:chests/stronghold_library,minecraft:chests/ancient_city,minecraft:chests/woodland_mansion")).split(",")) {
            Map<String, Double> n = roll(t, 2000); double all = n.values().stream().mapToDouble(x -> x).sum();
            StringBuilder s = new StringBuilder(String.format(Locale.ROOT, "%s: %.2f items;", t, all));
            n.entrySet().stream().filter(e -> t.startsWith(TB) || e.getKey().startsWith(TB)).sorted((a, b) -> Double.compare(b.getValue(), a.getValue())).forEach(e -> s.append(String.format(Locale.ROOT, " %s %.3f", e.getKey().replace("minecraft:", "").replace(TB, "~"), e.getValue())));
            log(s.toString());
        }
        check("rolled", true);
    }

    // ---- look ----
    private static void look() {
        var places = places();
        for (String c : CAVES) {
            int shots = 0;
            for (BlockPos b : places.getOrDefault(c, List.of())) {
                if (shots >= 2) break;
                BlockPos open = server(p -> { ServerLevel l = p.serverLevel(); BlockPos best = null; int most = 0;
                    for (int dx = -24; dx <= 24; dx += 6) for (int dz = -24; dz <= 24; dz += 6) for (int y = -50; y < 50; y += 4) {
                        BlockPos q = new BlockPos(b.getX() + dx, y, b.getZ() + dz); if (!l.getBlockState(q).isAir() || !biome(l, q.getX(), y, q.getZ()).endsWith(c)) continue;
                        int n = 0; for (int k = 1; k < 16; k++) { if (l.getBlockState(q.east(k)).isAir()) n++; if (l.getBlockState(q.west(k)).isAir()) n++; if (l.getBlockState(q.north(k)).isAir()) n++; if (l.getBlockState(q.south(k)).isAir()) n++; }
                        if (n > most) { most = n; best = q; } }
                    return most > 24 ? best : null; });
                if (open == null) continue;
                srv(p -> { p.teleportTo(p.serverLevel(), open.getX() + .5, open.getY(), open.getZ() + .5, 45, 15); p.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.NIGHT_VISION, 999999, 0, false, false)); });
                sleep(9000); shot("tb_" + c + "_" + ++shots); log("picture of " + c + " at " + open);
                srv(p -> p.teleportTo(p.serverLevel(), open.getX() + .5, open.getY(), open.getZ() + .5, 225, 10)); sleep(2500); shot("tb_" + c + "_" + shots + "_back");
            }
            check(c + ": " + shots + " pictures", shots > 0);
        }
    }
}
