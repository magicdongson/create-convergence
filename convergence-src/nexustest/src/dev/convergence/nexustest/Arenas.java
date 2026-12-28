package dev.convergence.nexustest;

import static dev.convergence.nexustest.NexusTest.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.SectionPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Difficulty;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.LevelSettings;
import net.minecraft.world.level.WorldDataConfiguration;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.WorldOptions;
import net.minecraft.world.level.levelgen.presets.WorldPresets;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraft.world.level.levelgen.structure.placement.RandomSpreadStructurePlacement;
import net.minecraft.world.level.levelgen.structure.placement.StructurePlacement;

/**
 * The Cursed Pyramid on dunes and the Frosted Prison in tundra, in a new normal world: does the ground carry them?
 * Neither shapes the ground below it, so a base on uneven land hangs over air or is buried. For every biome it
 *  1. looks for the sites where the game itself would build and measures the bare ground under a base of that size,
 *  2. lets the game build at every one of them and counts the columns with air or water under the real pieces,
 *  3. takes two pictures of the nearest building from opposite corners.
 * Both numbers are averages over all sites and are compared with the mod's own biome (desert, snowy plains), which runs through the same steps:
 * one building over a canyon says nothing about a biome. arenas.py starts it.
 * With -Dnexustest.find=true it only looks for the nearest buildings and makes no land, see find().
 */
final class Arenas {
    private static final int STEP = 4, SITES = 12, REGIONS = 48;
    /** A column counts as bad when the ground is this far above or below the ground the building was set on. */
    private static final int OFF = 8;
    /** A share over all sites above this, and above the one of the mod's own biome, is a FAIL: for uneven ground and for hanging columns alike. The pictures decide in the end. */
    private static final double BAD = 0.25;

    /** Spacing and separation to compare in find(): the mod's own, and the one of WORLD-042. */
    private static final int[][] GRIDS = {{80, 50}, {40, 25}};
    /** find() looks at least this far, for the list of biomes, and gives up at the second number. In blocks. */
    private static final int LOOK = 20000, GIVE_UP = 80000;
    /** Minutes for the buildings of one biome. After that no new site is started, but never fewer than FEWEST are done. */
    private static final double MINUTES = Double.parseDouble(System.getProperty("nexustest.minutes", "5.5"));
    private static final int FEWEST = 5;

    /** Averages over all sites of a biome: columns on uneven ground, columns that hang. */
    record Shares(double uneven, double hanging) {}
    /** A building the game set by itself: its pieces, the point that gave the height, and that height. */
    record Built(List<BoundingBox> boxes, BoundingBox all, BlockPos point, int base) {}

    record Arena(String structure, int wide, int deep, String own, String... added) {}
    private static final Arena[] ALL = {
        new Arena("cataclysm:cursed_pyramid", 94, 89, "minecraft:desert", "natures_spirit:lively_dunes"),
        new Arena("cataclysm:frosted_prison", 175, 143, "minecraft:snowy_plains", "natures_spirit:tundra")};

    /** The bare ground below a building against the ground it was set on. */
    record Ground(int base, int columns, int low, int high, double mean, int bad, int water) {
        double share() { return columns == 0 ? 1 : (double) bad / columns; }
        @Override public String toString() {
            return String.format(Locale.ROOT, "set on y %d, ground %+d to %+d (spread %d), %.1f off on average, %.0f%% of %d columns more than %d off, %.0f%% under water",
                    base, low, high, high - low, mean, 100 * share(), columns, OFF, columns == 0 ? 0 : 100.0 * water / columns);
        }
    }

    static void main() {
        world();
        if (Boolean.getBoolean("nexustest.find")) { for (Arena a : ALL) for (int[] grid : GRIDS) find(a, grid[0], grid[1]); return; }
        for (Arena a : ALL) {
            Shares own = new Shares(0, 0);
            try { own = biome(a, a.own, null); } catch (RuntimeException x) { check(a.structure + " in " + a.own + ": " + x, false); }
            for (String b : a.added) try { biome(a, b, own); } catch (RuntimeException x) { check(a.structure + " in " + b + ": " + x, false); }
        }
    }

    private static void world() {
        run(() -> {
            GameRules r = new GameRules();
            r.getRule(GameRules.RULE_DOMOBSPAWNING).set(false, null);
            r.getRule(GameRules.RULE_DAYLIGHT).set(false, null);
            r.getRule(GameRules.RULE_WEATHER_CYCLE).set(false, null);
            mc.createWorldOpenFlows().createFreshLevel(WORLD, new LevelSettings(WORLD, GameType.SPECTATOR, false, Difficulty.PEACEFUL, true, r, WorldDataConfiguration.DEFAULT),
                    new WorldOptions(Long.getLong("nexustest.seed", 20261227L), true, false), a -> a.registryOrThrow(Registries.WORLD_PRESET).getHolderOrThrow(WorldPresets.NORMAL).value().createWorldDimensions(), mc.screen);
        });
        until(() -> { yes(); return mc.player != null; }, 900000); // real land takes longer than the flat world inWorld() waits for
        inWorld("normal world created");
        srv(p -> { p.setGameMode(GameType.SPECTATOR); p.serverLevel().setDayTime(6000); });
        run(() -> { mc.options.hideGui = true; mc.getToasts().clear(); });
        log("seed " + server(p -> p.serverLevel().getSeed()));
    }

    /** own: what the mod's own biome gave, or null when this is that biome. Without any site both shares are 0. */
    private static Shares biome(Arena a, String biome, Shares own) {
        String name = a.structure + " in " + biome;
        check(name + ": the biome is allowed", server(p -> structure(p.serverLevel(), a).biomes().contains(biome(p.serverLevel(), biome))));
        List<ChunkPos> sites = sites(a, biome);
        if (!check2(name + ": " + sites.size() + " sites within " + REGIONS + " regions", !sites.isEmpty())) return new Shares(0, 0);
        double sum = 0; int worst = 0;
        for (ChunkPos c : sites) {
            Ground g = server(p -> {
                BlockPos m = new BlockPos(c.getMinBlockX() + 7, 0, c.getMinBlockZ() + 7);
                return ground(p.serverLevel(), height(p.serverLevel(), m.getX(), m.getZ()), List.of(new BoundingBox(m.getX() - a.wide / 2, 0, m.getZ() - a.deep / 2, m.getX() + a.wide / 2, 0, m.getZ() + a.deep / 2)));
            });
            log("site " + a.structure + " " + biome + " " + c.getMinBlockX() + " " + c.getMinBlockZ() + ": " + g);
            sum += g.share(); worst = Math.max(worst, g.high - g.low);
        }
        double share = sum / sites.size();
        String text = String.format(Locale.ROOT, "%s: over %d sites %.0f%% of the ground is more than %d blocks off, worst spread %d", name, sites.size(), 100 * share, OFF, worst);
        judge(text, share, own == null ? null : own.uneven);
        return new Shares(share, visit(a, biome, sites, own));
    }

    /** The mod's own biome is only written down, the others are held against it. */
    private static void judge(String text, double share, Double own) {
        if (own == null) log("own biome, " + text);
        else check(text + String.format(Locale.ROOT, " (own biome %.0f%%)", 100 * own), share <= Math.max(BAD, own));
    }

    private static boolean check2(String s, boolean ok) { check(s, ok); return ok; }

    // ---- finding ----
    private static Structure structure(ServerLevel l, Arena a) { return l.registryAccess().registryOrThrow(Registries.STRUCTURE).getHolderOrThrow(ResourceKey.create(Registries.STRUCTURE, ResourceLocation.parse(a.structure))).value(); }
    private static Holder<Biome> biome(ServerLevel l, String id) { return l.registryAccess().registryOrThrow(Registries.BIOME).getHolderOrThrow(ResourceKey.create(Registries.BIOME, ResourceLocation.parse(id))); }
    /** Asking the generator for one column takes a few milliseconds, and the same columns are asked for twice. */
    private static final java.util.Map<Long, Integer> HEIGHTS = new java.util.concurrent.ConcurrentHashMap<>();
    private static int height(ServerLevel l, int x, int z) { return HEIGHTS.computeIfAbsent(ChunkPos.asLong(x, z), k -> bare(l, x, z)); }
    private static int bare(ServerLevel l, int x, int z) { return l.getChunkSource().getGenerator().getBaseHeight(x, z, Heightmap.Types.WORLD_SURFACE_WG, l, l.getChunkSource().randomState()); }

    /** Chunks where the game would start this building in this biome, nearest region first. Asks only the placement and the biome map, so no land is made. */
    private static List<ChunkPos> sites(Arena a, String biome) {
        List<ChunkPos> out = new ArrayList<>();
        for (int r = 0; r <= REGIONS && out.size() < SITES; r++) {
            int ring = r;
            out.addAll(server(p -> {
                ServerLevel l = p.serverLevel();
                var state = l.getChunkSource().getGeneratorState();
                var key = ResourceKey.create(Registries.STRUCTURE, ResourceLocation.parse(a.structure));
                var source = l.getChunkSource().getGenerator().getBiomeSource();
                java.util.function.Predicate<Holder<Biome>> fits = h -> h.is(ResourceLocation.parse(biome));
                List<ChunkPos> found = new ArrayList<>();
                for (var pl : state.getPlacementsForStructure(l.registryAccess().registryOrThrow(Registries.STRUCTURE).getHolderOrThrow(key))) {
                    if (!(pl instanceof RandomSpreadStructurePlacement s)) continue;
                    for (int i = -ring; i <= ring; i++) for (int j = -ring; j <= ring; j++) {
                        if (Math.max(Math.abs(i), Math.abs(j)) != ring) continue;
                        ChunkPos c = s.getPotentialStructureChunk(state.getLevelSeed(), i * s.spacing(), j * s.spacing());
                        int x = c.getMinBlockX() + 7, z = c.getMinBlockZ() + 7;
                        if (!fits.test(source.getNoiseBiome(x >> 2, 16, z >> 2, state.randomState().sampler()))) continue;
                        if (!fits.test(source.getNoiseBiome(x >> 2, height(l, x, z) >> 2, z >> 2, state.randomState().sampler()))) continue;
                        if (s.isStructureChunk(state, c.x, c.z)) found.add(c);
                    }
                }
                return found;
            }));
        }
        out.sort(java.util.Comparator.comparingDouble(c -> Math.hypot(c.getMinBlockX(), c.getMinBlockZ())));
        return out.size() > SITES ? out.subList(0, SITES) : out;
    }

    record Found(int x, int z, String biome) {
        double away() { return Math.hypot(x, z); }
        @Override public String toString() { return String.format(Locale.ROOT, "%.0f blocks at %d %d in %s", away(), x, z, biome); }
    }

    /**
     * The nearest building to 0 0 for a grid, over all biomes it may stand in. Each place of the grid goes to the structure's own code, the call the game makes when
     * it plans a chunk, so biome and refused places are the game's answer. It stops when no place further out can be nearer than the best one.
     */
    private static void find(Arena a, int spacing, int separation) {
        String name = a.structure + " " + spacing + "/" + separation;
        List<Found> found = new ArrayList<>(); int tries = 0; long began = System.currentTimeMillis();
        for (int r = 0; ; r++) {
            double least = Math.max(0, r * spacing - (spacing - separation)) * 16.0;  // nothing in this ring or behind it is nearer
            double best = found.stream().mapToDouble(Found::away).min().orElse(Double.MAX_VALUE);
            if (least > GIVE_UP || least > LOOK && best <= least) break;
            for (int i = -r; i <= r; i++) for (int j = -r; j <= r; j += Math.abs(i) == r || r == 0 ? 1 : 2 * r) {
                int gx = i, gz = j; tries++;
                Found f = server(p -> at(p.serverLevel(), a, spacing, separation, gx, gz));
                if (f != null) found.add(f);
            }
        }
        found.sort(java.util.Comparator.comparingDouble(Found::away));
        log(String.format(Locale.ROOT, "looked %s: %d buildings in %d places, %.0f s", name, found.size(), tries, (System.currentTimeMillis() - began) / 1000.0));
        for (Found f : found.subList(0, Math.min(5, found.size()))) log("  " + f);
        var first = new java.util.LinkedHashMap<String, Found>();
        for (Found f : found) first.putIfAbsent(f.biome, f);
        for (Found f : first.values()) log("  first in its biome: " + f);
        if (!check2("nearest " + name + ": " + (found.isEmpty() ? "none within " + GIVE_UP : found.get(0)), !found.isEmpty())) return;
        // the grid the world really has: the game must plan the same building there
        if (server(p -> ((RandomSpreadStructurePlacement) placement(p.serverLevel(), a)).spacing()) == spacing) {
            ChunkPos c = new ChunkPos(found.get(0).x >> 4, found.get(0).z >> 4);
            check(name + ": the game plans it there itself", server(p -> { var s = p.serverLevel().getChunk(c.x, c.z, ChunkStatus.STRUCTURE_STARTS).getStartForStructure(structure(p.serverLevel(), a)); return s != null && s.isValid(); }));
        }
    }

    private static StructurePlacement placement(ServerLevel l, Arena a) {
        var key = ResourceKey.create(Registries.STRUCTURE, ResourceLocation.parse(a.structure));
        return l.getChunkSource().getGeneratorState().getPlacementsForStructure(l.registryAccess().registryOrThrow(Registries.STRUCTURE).getHolderOrThrow(key)).get(0);
    }

    /** The building of one cell of the grid, or null. The placement is the world's own with two numbers changed, so its salt and its rules stay. */
    private static Found at(ServerLevel l, Arena a, int spacing, int separation, int i, int j) {
        var ops = l.registryAccess().createSerializationContext(com.mojang.serialization.JsonOps.INSTANCE);
        StructurePlacement own = placement(l, a), grid = GRID.computeIfAbsent(a.structure + spacing + "/" + separation, k -> {
            var json = StructurePlacement.CODEC.encodeStart(ops, own).getOrThrow().getAsJsonObject();
            json.addProperty("spacing", spacing); json.addProperty("separation", separation);
            return StructurePlacement.CODEC.parse(ops, json).getOrThrow();
        });
        var chunks = l.getChunkSource(); var state = chunks.getGeneratorState(); var gen = chunks.getGenerator();
        ChunkPos c = ((RandomSpreadStructurePlacement) grid).getPotentialStructureChunk(state.getLevelSeed(), i * spacing, j * spacing);
        if (!grid.isStructureChunk(state, c.x, c.z)) return null;
        Structure s = structure(l, a);
        StructureStart start = s.generate(l.registryAccess(), gen, gen.getBiomeSource(), state.randomState(), l.getStructureManager(), state.getLevelSeed(), c, 0, l, s.biomes()::contains);
        if (!start.isValid()) return null;
        int x = c.getMinBlockX() + 7, z = c.getMinBlockZ() + 7;
        var biome = gen.getBiomeSource().getNoiseBiome(x >> 2, height(l, x, z) >> 2, z >> 2, state.randomState().sampler());
        return new Found(c.getMinBlockX(), c.getMinBlockZ(), biome.unwrapKey().map(k -> k.location().toString()).orElse("?"));
    }
    private static final java.util.Map<String, StructurePlacement> GRID = new java.util.HashMap<>();

    // ---- measuring ----
    private static Ground ground(ServerLevel l, int base, List<BoundingBox> boxes) {
        int n = 0, low = 999, high = -999, bad = 0, water = 0; double sum = 0;
        var gen = l.getChunkSource().getGenerator();
        for (int[] c : columns(boxes)) {
            int d = height(l, c[0], c[1]) - base;
            if (gen.getBaseHeight(c[0], c[1], Heightmap.Types.OCEAN_FLOOR_WG, l, l.getChunkSource().randomState()) < d + base) water++;
            n++; low = Math.min(low, d); high = Math.max(high, d); sum += Math.abs(d);
            if (Math.abs(d) > OFF) bad++;
        }
        return new Ground(base, n, low, high, n == 0 ? 0 : sum / n, bad, water);
    }

    private static List<int[]> columns(List<BoundingBox> boxes) {
        var seen = new java.util.LinkedHashMap<Long, int[]>();
        for (BoundingBox b : boxes) for (int x = Math.ceilDiv(b.minX(), STEP) * STEP; x <= b.maxX(); x += STEP) for (int z = Math.ceilDiv(b.minZ(), STEP) * STEP; z <= b.maxZ(); z += STEP)
            seen.putIfAbsent(ChunkPos.asLong(x, z), new int[]{x, z});
        return new ArrayList<>(seen.values());
    }

    // ---- looking ----
    /** Lets the game build at every site, then takes the pictures at the nearest one. Returns the share of hanging columns over all buildings. */
    private static double visit(Arena a, String biome, List<ChunkPos> sites, Shares own) {
        String name = a.structure + " in " + biome;
        Built first = null; int n = 0, refused = 0, most = 0; double sum = 0, worst = 0; long began = System.currentTimeMillis();
        List<Double> shares = new ArrayList<>();
        for (ChunkPos c : sites) {
            if (n >= FEWEST && System.currentTimeMillis() - began > MINUTES * 60000) { log(name + ": time is up after " + n + " buildings"); break; }
            Built b = built(a, c);
            if (b == null) { refused++; continue; }
            String at = c.getMinBlockX() + " " + c.getMinBlockZ();
            if (first == null) {
                first = b;
                log(name + ": " + b.boxes.size() + " pieces, " + b.all.getXSpan() + " x " + b.all.getZSpan() + " blocks, y " + b.all.minY() + " to " + b.all.maxY());
                for (int i = 0; i < Math.min(12, b.boxes.size()); i++) log("  piece " + i + " " + b.boxes.get(i));
            }
            Ground g = server(p -> ground(p.serverLevel(), b.base, b.boxes));
            int[] air = hanging(b);
            double share = air[0] == 0 ? 0 : (double) air[1] / air[0];
            log(String.format(Locale.ROOT, "built %s %s %s: %d of %d columns hang (%.0f%%), %d blocks at most, /tp %d %d %d; below the real pieces: %s", a.structure, biome, at, air[1], air[0], 100 * share, air[2],
                    b.point.getX(), b.base + 40, b.point.getZ(), g));
            n++; sum += share; shares.add(share); worst = Math.max(worst, share); most = Math.max(most, air[2]);
        }
        log(name + ": the game refused " + refused + " of " + sites.size() + " sites");
        if (first == null) {  // nothing grew by itself: put one there, the ground is the same
            ChunkPos c = sites.get(0);
            srv(p -> { p.teleportTo(c.getMinBlockX() + 7, 200, c.getMinBlockZ() + 7); });
            sleep(1000);
            for (int i = -10; i <= 10; i++) for (int j = -10; j <= 10; j++) { int x = c.x + i, z = c.z + j; srv(p -> p.serverLevel().getChunk(x, z)); }
            srv(p -> p.server.getCommands().performPrefixedCommand(p.createCommandSourceStack().withPermission(4), "place structure " + a.structure + " " + (c.getMinBlockX() + 7) + " 64 " + (c.getMinBlockZ() + 7)));
            log(name + ": placed by command, see the picture; only the bare ground is measured");
            BlockPos m = new BlockPos(c.getMinBlockX() + 7, 0, c.getMinBlockZ() + 7);
            pictures(a, biome, new BoundingBox(m.getX() - a.wide / 2, 0, m.getZ() - a.deep / 2, m.getX() + a.wide / 2, 0, m.getZ() + a.deep / 2), server(p -> height(p.serverLevel(), m.getX(), m.getZ())));
            check(name + ": a building stands by itself", false);
            return 0;
        }
        double share = sum / n, mean = share;
        double error = n < 2 ? 1 : Math.sqrt(shares.stream().mapToDouble(x -> (x - mean) * (x - mean)).sum() / (n - 1) / n);
        log(String.format(Locale.ROOT, "%s: that average is good to about %.0f points either way (standard error), %.1f minutes", name, 100 * error, (System.currentTimeMillis() - began) / 60000.0));
        judge(String.format(Locale.ROOT, "%s: over %d buildings %.0f%% of the columns have air or water between the ground and the building, worst building %.0f%%, %d blocks at most", name, n, 100 * share, 100 * worst, most),
                share, own == null ? null : own.hanging);
        pictures(a, biome, first.all, first.base);
        return share;
    }

    /** The building the game plans for this chunk, or null when it refuses the place. Makes no land yet. */
    private static Built built(Arena a, ChunkPos c) {
        StructureStart start = server(p -> p.serverLevel().getChunk(c.x, c.z, ChunkStatus.STRUCTURE_STARTS).getStartForStructure(structure(p.serverLevel(), a)));
        if (start == null || !start.isValid()) return null;
        List<BoundingBox> boxes = start.getPieces().stream().map(x -> x.getBoundingBox()).toList();
        // the pyramid is set on the ground of one point of its chunk, the prison on the ground at the middle of its first piece
        BlockPos point = a.structure.endsWith("pyramid") ? new BlockPos(c.getMinBlockX() + 7, 0, c.getMinBlockZ() + 7) : boxes.get(0).getCenter();
        return new Built(boxes, start.getBoundingBox(), point, server(p -> height(p.serverLevel(), point.getX(), point.getZ())));
    }

    /** Makes the land with the building and counts. The chunks are held only for that long, and the player stays away, so nothing around them is made. */
    private static int[] hanging(Built b) {
        int x0 = SectionPos.blockToSectionCoord(b.all.minX()), x1 = SectionPos.blockToSectionCoord(b.all.maxX()), z0 = SectionPos.blockToSectionCoord(b.all.minZ()), z1 = SectionPos.blockToSectionCoord(b.all.maxZ());
        try {
            for (int x = x0; x <= x1; x++) for (int z = z0; z <= z1; z++) { int i = x, j = z; srv(p -> { p.serverLevel().setChunkForced(i, j, true); p.serverLevel().getChunk(i, j); }); } // one at a time, so the game goes on
            return server(p -> air(p.serverLevel(), b.base, b.boxes));
        } finally {
            srv(p -> { for (int x = x0; x <= x1; x++) for (int z = z0; z <= z1; z++) p.serverLevel().setChunkForced(x, z, false); });
        }
    }

    /** Columns where the bare ground lies lower than the building's floor and the building does not reach down to it, so air or water is between: {columns, hanging, deepest gap}. */
    private static int[] air(ServerLevel l, int base, List<BoundingBox> boxes) {
        int n = 0, hang = 0, most = 0;
        BlockPos.MutableBlockPos m = new BlockPos.MutableBlockPos();
        for (int[] c : columns(boxes)) {
            n++;
            int h = height(l, c[0], c[1]), gap = 0;
            if (h >= base - 1) continue;
            while (h + gap < base + 2 && l.getBlockState(m.set(c[0], h + gap, c[1])).canBeReplaced()) gap++;
            if (gap == 0 || h + gap >= base + 2) continue; // stands on the ground, or nothing above it here
            hang++; most = Math.max(most, gap);
        }
        return new int[]{n, hang, most};
    }

    /** From two opposite corners, so that all four sides are seen once. */
    private static void pictures(Arena a, String biome, BoundingBox all, int base) {
        double mx = (all.minX() + all.maxX()) / 2.0, mz = (all.minZ() + all.maxZ()) / 2.0, away = 0.5 * Math.max(all.getXSpan(), all.getZSpan()) + 25;
        for (int side : new int[]{-1, 1}) {
            double x = mx + side * away, z = mz + side * away, dx = mx - x, dz = mz - z;
            int y = Math.max(base, server(p -> height(p.serverLevel(), (int) x, (int) z))) + 35;
            float yaw = (float) Math.toDegrees(Math.atan2(-dx, dz)), pitch = (float) Math.toDegrees(Math.atan2(y - base, Math.sqrt(dx * dx + dz * dz)));
            srv(p -> p.teleportTo(p.serverLevel(), x, y, z, yaw, pitch));
            sleep(3000);
            boolean ready = until(() -> mc.level.getChunkSource().hasChunk((int) mx >> 4, (int) mz >> 4) && mc.level.getChunkSource().hasChunk((int) (mx - side * away / 2) >> 4, (int) (mz - side * away / 2) >> 4)
                    && mc.levelRenderer.hasRenderedAllSections(), 180000);
            sleep(4000);
            String file = "arena_" + a.structure.split(":")[1] + "_" + biome.split(":")[1] + (side < 0 ? "_northwest" : "_southeast");
            check(file + ".png: the land was drawn", ready);
            shot(file);
        }
    }
}
