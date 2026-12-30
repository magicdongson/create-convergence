package dev.convergence.nexustest;

import static dev.convergence.nexustest.NexusTest.*;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.SectionPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelSettings;
import net.minecraft.world.level.WorldDataConfiguration;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.WorldOptions;
import net.minecraft.world.level.levelgen.presets.WorldPresets;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.PoolElementStructurePiece;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraft.world.level.levelgen.structure.placement.RandomSpreadStructurePlacement;
import net.minecraft.world.phys.AABB;

/**
 * Villages Unbound in a normal world: where the game sets its five villages, what they are made of, what they hold, what else stands there, who lives there, how they look.
 * --part: kinds with commas between them (cold_ocean, cold_taiga, jungle, mushroom_fields, nether; "all" is all), then after a slash what to do:
 * "sites" (or "sites/20") plans many of them without making land, "build" (the default) makes the nearest and takes pictures, "live" lets its people look for work, "time" makes plain land and measures,
 * "trades" lists what villagers sell, "pack" (for the whole pack) lists the trades and then does "live".
 */
final class Villages {
    private static final String NS = "villages_unbound";
    private static final String[] KINDS = {"cold_ocean", "cold_taiga", "jungle", "mushroom_fields", "nether"};
    /** What nobody should find for nothing in a village. */
    private static final List<String> RICH = List.of("diamond_block", "gold_block", "raw_gold_block", "emerald_block", "netherite_block", "enchanting_table", "ender_chest", "beacon");
    private static final int REGIONS = 40;

    record Site(ChunkPos chunk, String biome, List<BoundingBox> boxes, List<String> parts) {
        BoundingBox all() { return BoundingBox.encapsulatingBoxes(boxes).orElseThrow(); }
    }

    static void main() {
        String[] part = System.getProperty("nexustest.part", "").split("/");
        List<String> kinds = part[0].isEmpty() || part[0].equals("all") ? List.of(KINDS) : List.of(part[0].split(","));
        String what = part.length > 1 ? part[1] : "build";
        world();
        if (what.equals("time")) { time(); return; }
        if (what.equals("trades") || what.equals("pack")) trades();
        if (what.equals("trades")) return;
        for (String k : kinds) try {
            biomes(k);
            List<Site> sites = sites(k, what.equals("sites") ? part.length > 2 ? Integer.parseInt(part[2]) : 12 : 1);
            check(k + ": " + sites.size() + " villages found", !sites.isEmpty());
            for (Site s : sites) plan(k, s);
            if (what.equals("sites") || sites.isEmpty()) continue;
            build(k, sites.get(0));
            if (what.equals("live") || what.equals("pack")) live(k, sites.get(0));
            pictures(k, sites.get(0));
        } catch (RuntimeException x) { x.printStackTrace(); check(k + ": " + x, false); }
    }

    private static void world() {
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
        log("seed " + server(p -> p.serverLevel().getSeed()));
    }

    private static ServerLevel level(net.minecraft.server.level.ServerPlayer p, String kind) { return p.server.getLevel(kind.equals("nether") ? Level.NETHER : Level.OVERWORLD); }
    private static Structure structure(ServerLevel l, String kind) { return l.registryAccess().registryOrThrow(Registries.STRUCTURE).get(ResourceLocation.fromNamespaceAndPath(NS, "village_" + kind)); }
    private static String name(ServerLevel l, Structure s) { return String.valueOf(l.registryAccess().registryOrThrow(Registries.STRUCTURE).getKey(s)); }

    /** The biomes the village may stand in, and which of the pack's worlds really have them. */
    private static void biomes(String kind) {
        log(kind + " biomes: " + server(p -> {
            ServerLevel l = level(p, kind); var real = l.getChunkSource().getGenerator().getBiomeSource().possibleBiomes();
            return structure(l, kind).biomes().stream().map(h -> h.unwrapKey().map(k -> k.location().toString()).orElse("?") + (real.contains(h) ? "" : "(not in this world)")).sorted().toList().toString();
        }));
    }

    // ---- finding ----
    /** Nearest first by rings of the grid. The game itself plans each chunk, so every rule and every mod has its say. */
    private static List<Site> sites(String kind, int wanted) {
        List<Site> out = new ArrayList<>(); int tried = 0, fits = 0; long t = System.currentTimeMillis();
        for (int r = 0; r <= REGIONS && out.size() < wanted; r++) for (int i = -r; i <= r; i++) for (int j = -r; j <= r; j += Math.abs(i) == r || r == 0 ? 1 : 2 * r) {
            if (out.size() >= wanted) break;
            int gx = i, gz = j; tried++;
            ChunkPos c = server(p -> {
                ServerLevel l = level(p, kind); var state = l.getChunkSource().getGeneratorState(); var gen = l.getChunkSource().getGenerator();
                var h = l.registryAccess().registryOrThrow(Registries.STRUCTURE).wrapAsHolder(structure(l, kind));
                if (!(state.getPlacementsForStructure(h).get(0) instanceof RandomSpreadStructurePlacement s)) return null;
                ChunkPos at = s.getPotentialStructureChunk(state.getLevelSeed(), gx * s.spacing(), gz * s.spacing());
                int x = at.getMiddleBlockX(), z = at.getMiddleBlockZ(), y = kind.equals("nether") ? 37 : 64;
                // a wide first look: any of the village's biomes near by at any height, the game decides afterwards
                for (int dx = -24; dx <= 24; dx += 24) for (int dz = -24; dz <= 24; dz += 24) for (int up : kind.equals("nether") ? new int[]{0, 30} : new int[]{0, 40, 90})
                    if (structure(l, kind).biomes().contains(gen.getBiomeSource().getNoiseBiome((x + dx) >> 2, (y + up) >> 2, (z + dz) >> 2, state.randomState().sampler()))) return at;
                return null;
            });
            if (c == null) continue;
            fits++;
            Site s = server(p -> site(level(p, kind), kind, c));
            if (s != null) out.add(s); else log("no " + kind + " at chunk " + c + " though its biome is there");
        }
        log(String.format(Locale.ROOT, "%s: %d places of the grid, %d in or near its biomes, %d villages, %.0f s", kind, tried, fits, out.size(), (System.currentTimeMillis() - t) / 1000.0));
        return out;
    }

    private static Site site(ServerLevel l, String kind, ChunkPos c) {
        StructureStart start = l.getChunk(c.x, c.z, ChunkStatus.STRUCTURE_STARTS).getStartForStructure(structure(l, kind));
        if (start == null || !start.isValid()) return null;
        List<BoundingBox> boxes = new ArrayList<>(); List<String> parts = new ArrayList<>();
        for (var x : start.getPieces()) {
            boxes.add(x.getBoundingBox());
            String e = x instanceof PoolElementStructurePiece q ? q.getElement().toString() : x.toString();
            var m = java.util.regex.Pattern.compile("([a-z_]+:[a-z0-9_/]+)").matcher(e);
            parts.add(m.find() ? m.group(1).replace(NS + ":village/", "").replace("minecraft:", "") : e);
        }
        BlockPos mid = boxes.get(0).getCenter();
        return new Site(c, l.getChunkSource().getGenerator().getBiomeSource().getNoiseBiome(mid.getX() >> 2, mid.getY() >> 2, mid.getZ() >> 2, l.getChunkSource().randomState().sampler()).unwrapKey().map(k -> k.location().toString()).orElse("?"), boxes, parts);
    }

    // ---- the plan, before any land is made ----
    private static void plan(String kind, Site s) {
        BoundingBox a = s.all();
        Map<String, Integer> sort = new TreeMap<>(); for (String x : s.parts) sort.merge(x.contains("/") ? x.substring(0, x.lastIndexOf('/')) : x, 1, Integer::sum);
        String at = kind + " at " + s.boxes.get(0).getCenter().toShortString();
        log(String.format(Locale.ROOT, "plan %s in %s: %d pieces %s, %d x %d, y %d to %d", at, s.biome, s.boxes.size(), sort, a.getXSpan(), a.getZSpan(), a.minY(), a.maxY()));
        check(at + ": more than a middle and its people, " + s.parts.stream().filter(x -> x.contains("house") || x.contains("streets")).count() + " streets and houses",
                s.parts.stream().filter(x -> x.contains("house") || x.contains("streets")).count() >= 6);
        ground(kind, s, at);
        List<String> hits = server(p -> {
            ServerLevel l = level(p, kind); List<String> found = new ArrayList<>();
            for (int x = s.chunk.x - 14; x <= s.chunk.x + 14; x++) for (int z = s.chunk.z - 14; z <= s.chunk.z + 14; z++)
                for (var e : l.getChunk(x, z, ChunkStatus.STRUCTURE_STARTS).getAllStarts().entrySet()) {
                    StructureStart o = e.getValue();
                    if (!o.isValid() || e.getKey() == structure(l, kind) && x == s.chunk.x && z == s.chunk.z) continue;
                    long n = o.getPieces().stream().filter(q -> s.boxes.stream().anyMatch(b -> b.intersects(q.getBoundingBox()))).count();
                    if (n > 0) found.add(name(l, e.getKey()) + " (" + n + " pieces, y " + o.getBoundingBox().minY() + " to " + o.getBoundingBox().maxY() + ")");
                }
            return found;
        });
        check(at + ": no other building in it " + hits, hits.isEmpty());
    }

    /** What the bare land has under the pieces: how much is water or lava, how far the ground is away. */
    private static void ground(String kind, Site s, String at) {
        int[] r = server(p -> {
            ServerLevel l = level(p, kind); var gen = l.getChunkSource().getGenerator(); var rs = l.getChunkSource().randomState();
            int n = 0, wet = 0, below = 0, above = 0, solid = 0, deepest = 0;
            for (BoundingBox b : s.boxes) for (int x = Math.ceilDiv(b.minX(), 6) * 6; x <= b.maxX(); x += 6) for (int z = Math.ceilDiv(b.minZ(), 6) * 6; z <= b.maxZ(); z += 6) {
                n++;
                if (kind.equals("nether")) {
                    var col = gen.getBaseColumn(x, z, l, rs);
                    int floor = s.boxes.get(0).minY() + 5;
                    if (!col.getBlock(floor - 5).getFluidState().isEmpty() || !col.getBlock(31).getFluidState().isEmpty()) wet++;
                    if (!col.getBlock(floor + 2).isAir()) solid++;
                    int y = floor; while (y > 1 && col.getBlock(y).isAir()) y--;
                    if (floor - y > 6) below++;
                    deepest = Math.max(deepest, floor - y);
                } else {
                    int top = gen.getBaseHeight(x, z, Heightmap.Types.WORLD_SURFACE_WG, l, rs), bed = gen.getBaseHeight(x, z, Heightmap.Types.OCEAN_FLOOR_WG, l, rs);
                    if (bed < top) wet++;
                    if (b.minY() - top > 8) below++;
                    if (top - b.minY() > 12) above++;
                    deepest = Math.max(deepest, b.minY() - bed);
                }
            }
            return new int[]{n, wet, below, above, solid, deepest};
        });
        double n = Math.max(1, r[0]);
        String text = String.format(Locale.ROOT, "%s: of %d columns %.0f%% in water or lava, %.0f%% hang over the ground, %.0f%% buried, %.0f%% inside rock, deepest gap %d", at, r[0], 100 * r[1] / n, 100 * r[2] / n, 100 * r[3] / n, 100 * r[4] / n, r[5]);
        if (kind.equals("cold_ocean")) check(text + ", floor " + s.boxes.get(0).minY(), r[1] / n >= 0.75 && Math.abs(s.boxes.get(0).minY() - 63) <= 5);
        else check(text, r[1] / n <= 0.27 && (r[2] + r[3]) / n <= 0.3);
    }

    // ---- the land ----
    private static void force(String kind, BoundingBox a, boolean on) {
        for (int x = SectionPos.blockToSectionCoord(a.minX() - 8); x <= SectionPos.blockToSectionCoord(a.maxX() + 8); x++) for (int z = SectionPos.blockToSectionCoord(a.minZ() - 8); z <= SectionPos.blockToSectionCoord(a.maxZ() + 8); z++) {
            int i = x, j = z; srv(p -> { level(p, kind).setChunkForced(i, j, on); if (on) level(p, kind).getChunk(i, j); });
        }
    }

    private static void build(String kind, Site s) {
        BoundingBox a = s.all(); long t = System.currentTimeMillis();
        force(kind, a, true);
        log(String.format(Locale.ROOT, "%s: land made in %.1f s", kind, (System.currentTimeMillis() - t) / 1000.0));
        sleep(3000);
        srv(p -> {
            ServerLevel l = level(p, kind); Map<String, Integer> rich = new TreeMap<>(), loot = new TreeMap<>(), items = new TreeMap<>(), work = new TreeMap<>(); int beds = 0, jig = 0, lava = 0;
            java.util.Set<Long> seen = new java.util.HashSet<>();
            for (BoundingBox b : s.boxes) for (BlockPos q : BlockPos.betweenClosed(b.minX(), b.minY(), b.minZ(), b.maxX(), b.maxY(), b.maxZ())) {
                var st = l.getBlockState(q); if (st.isAir() || !seen.add(q.asLong())) continue;
                String id = BuiltInRegistries.BLOCK.getKey(st.getBlock()).getPath();
                if (RICH.contains(id)) rich.merge(id, 1, Integer::sum);
                if (st.getBlock() instanceof BedBlock && st.getValue(BedBlock.PART) == net.minecraft.world.level.block.state.properties.BedPart.HEAD) beds++;
                if (st.is(Blocks.JIGSAW)) jig++;
                if (st.is(Blocks.LAVA)) lava++;
                if (net.minecraft.world.entity.ai.village.poi.PoiTypes.forState(st).map(h -> h.is(net.minecraft.tags.PoiTypeTags.ACQUIRABLE_JOB_SITE)).orElse(false)) work.merge(id, 1, Integer::sum);
                var be = l.getBlockEntity(q);
                if (be instanceof RandomizableContainerBlockEntity c && c.getLootTable() != null) loot.merge(c.getLootTable().location().toString(), 1, Integer::sum);
                else if (be instanceof net.minecraft.world.Container c) for (int i = 0; i < c.getContainerSize(); i++) if (!c.getItem(i).isEmpty()) items.merge(BuiltInRegistries.ITEM.getKey(c.getItem(i).getItem()).toString(), c.getItem(i).getCount(), Integer::sum);
            }
            Map<String, Integer> people = new TreeMap<>(), shown = new TreeMap<>();
            for (Entity e : l.getEntities((Entity) null, AABB.of(a).inflate(8), x -> true)) {
                String id = BuiltInRegistries.ENTITY_TYPE.getKey(e.getType()).getPath();
                people.merge(e instanceof Villager v ? "villager " + v.getVillagerData().getType() + (v.isBaby() ? " child" : "") : id, 1, Integer::sum);
                if (e instanceof net.minecraft.world.entity.decoration.ItemFrame f && !f.getItem().isEmpty()) shown.merge(BuiltInRegistries.ITEM.getKey(f.getItem().getItem()) + (f.getItem().isEnchanted() ? " enchanted" : ""), 1, Integer::sum);
                if (e instanceof net.minecraft.world.entity.decoration.ArmorStand f) for (var i : f.getAllSlots()) if (!i.isEmpty()) shown.merge("stand " + BuiltInRegistries.ITEM.getKey(i.getItem()), 1, Integer::sum);
            }
            log(kind + " beds " + beds + ", work places " + work + ", lava blocks " + lava);
            log(kind + " chests " + loot); log(kind + " items lying in blocks " + items); log(kind + " on show " + shown); log(kind + " who is there " + people);
            check(kind + ": no rich blocks " + rich, rich.isEmpty());
            check(kind + ": no joints left over " + jig, jig == 0);
            var bad = loot.keySet().stream().filter(x -> !x.startsWith("minecraft:chests/village/") && !x.startsWith("settlements:")).toList();
            check(kind + ": only village loot, not " + bad, bad.isEmpty());
            check(kind + ": no enchanted books or tipped arrows lying around", items.keySet().stream().noneMatch(x -> x.endsWith("enchanted_book") || x.endsWith("tipped_arrow")));
            int n = people.entrySet().stream().filter(x -> x.getKey().startsWith("villager")).mapToInt(Map.Entry::getValue).sum();
            check(kind + ": people live there, " + n + " of them for " + beds + " beds", n >= 4 && beds >= 4);
        });
    }

    /** Ten minutes of the game's time in the morning, with a player near by: do they find work, beds, and do they trade? */
    private static void live(String kind, Site s) {
        BlockPos m = s.boxes.get(0).getCenter();
        srv(p -> { p.teleportTo(level(p, kind), m.getX(), m.getY() + 12, m.getZ(), 0, 40); level(p, kind).setDayTime(2500); p.server.tickRateManager().requestGameToSprint(12000); });
        until(() -> !mc.getSingleplayerServer().tickRateManager().isSprinting(), 400000);
        srv(p -> {
            ServerLevel l = level(p, kind); Map<String, Integer> jobs = new TreeMap<>(), sold = new TreeMap<>(); int n = 0, home = 0, trades = 0, moving = 0;
            for (Villager v : l.getEntitiesOfClass(Villager.class, AABB.of(s.all()).inflate(16))) {
                n++; jobs.merge(v.getVillagerData().getProfession().name(), 1, Integer::sum);
                if (v.getBrain().hasMemoryValue(net.minecraft.world.entity.ai.memory.MemoryModuleType.HOME)) home++;
                var offers = v.getOffers(); if (!offers.isEmpty()) trades++;
                offers.forEach(o -> sold.merge(BuiltInRegistries.ITEM.getKey(o.getResult().getItem()).toString(), 1, Integer::sum));
            }
            log(kind + " after 12000 ticks: " + n + " people, " + home + " with a bed, " + trades + " with trades, jobs " + jobs); log(kind + " they sell " + sold);
            check(kind + ": at least half have a bed (" + home + " of " + n + ")", home * 2 >= n && n > 0);
            check(kind + ": some of them work and trade (" + trades + ")", trades >= 3);
        });
        srv(p -> level(p, kind).setDayTime(6000));
    }

    /** Everything every villager can sell, by level, in twenty rolls each: to be read against the ages. */
    private static void trades() {
        srv(p -> {
            var v = net.minecraft.world.entity.EntityType.VILLAGER.create(p.serverLevel()); v.setPos(p.position()); int n = 0;
            for (var job : BuiltInRegistries.VILLAGER_PROFESSION) {
                var all = net.minecraft.world.entity.npc.VillagerTrades.TRADES.get(job); if (all == null) continue;
                for (int level = 1; level <= 5; level++) {
                    var got = new java.util.TreeSet<String>(); if (all.get(level) == null) continue;
                    for (var t : all.get(level)) for (int i = 0; i < 20; i++) try { var o = t.getOffer(v, p.getRandom()); if (o != null) got.add(BuiltInRegistries.ITEM.getKey(o.getResult().getItem()).toString()); } catch (RuntimeException x) { got.add("error " + x); }
                    got.remove("minecraft:emerald"); n += got.size();
                    log("sells " + BuiltInRegistries.VILLAGER_PROFESSION.getKey(job) + " " + level + " " + got);
                }
            }
            check(n + " goods listed", n > 50);
        });
    }

    // ---- time ----
    /** Makes the same square of land chunk by chunk. Run it once with and once without the mod: the difference is the cost. */
    private static void time() {
        for (String kind : new String[]{"cold_taiga", "nether"}) for (int round = 0; round < 3; round++) {
            int x0 = 400 + round * 60, side = 24; long t = System.nanoTime();
            for (int x = 0; x < side; x++) for (int z = 0; z < side; z++) { int i = x0 + x, j = 400 + z; srv(p -> level(p, kind).getChunk(i, j)); }
            log(String.format(Locale.ROOT, "time %s round %d: %d chunks, %.1f ms each", kind.equals("nether") ? "nether" : "overworld", round, side * side, (System.nanoTime() - t) / 1e6 / side / side));
        }
        for (String kind : new String[]{"cold_taiga", "nether"}) {  // only the planning, over enough of the grid to meet many places for a village
            long t = System.nanoTime(); int side = 150;
            for (int x = 0; x < side; x++) { int i = x; srv(p -> { for (int z = 0; z < side; z++) level(p, kind).getChunk(-1000 - i, -1000 - z, ChunkStatus.STRUCTURE_STARTS); }); }
            log(String.format(Locale.ROOT, "time %s planning: %d chunks, %.3f ms each", kind.equals("nether") ? "nether" : "overworld", side * side, (System.nanoTime() - t) / 1e6 / side / side));
        }
        check("land was made", true);
    }

    // ---- looking ----
    private static void pictures(String kind, Site s) {
        BoundingBox a = s.all(); BlockPos m = s.boxes.get(0).getCenter(); boolean low = kind.equals("nether");
        srv(p -> p.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.NIGHT_VISION, -1, 0, false, false)));
        int floor = low ? s.boxes.get(0).minY() + 5 : s.boxes.get(0).minY();
        double far = 0.5 * Math.max(a.getXSpan(), a.getZSpan());
        double[][] eyes = low ? new double[][]{{-18, 16, -18}, {18, 16, 18}, {-34, 20, 10}, {8, 6, -14}} : new double[][]{{-far - 15, 55, -far - 15}, {far + 15, 55, far + 15}, {-32, 22, 26}, {24, 12, -28}};
        for (int i = 0; i < eyes.length; i++) {
            double x = m.getX() + eyes[i][0], y = floor + eyes[i][1], z = m.getZ() + eyes[i][2], dx = m.getX() - x, dz = m.getZ() - z;
            float yaw = (float) Math.toDegrees(Math.atan2(-dx, dz)), pitch = (float) Math.toDegrees(Math.atan2(y - floor - 4, Math.sqrt(dx * dx + dz * dz)));
            srv(p -> p.teleportTo(level(p, kind), x, y, z, yaw, pitch));
            sleep(3000);
            until(() -> mc.level.getChunkSource().hasChunk(m.getX() >> 4, m.getZ() >> 4) && mc.levelRenderer.hasRenderedAllSections(), 60000);
            sleep(5000);
            shot("village_" + kind + "_" + (i + 1));
        }
        force(kind, a, false);
    }
}
