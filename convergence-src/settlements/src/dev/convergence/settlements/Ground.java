package dev.convergence.settlements;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.Holder;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.NoiseColumn;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.chunk.ChunkGeneratorStructureState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.PoolElementStructurePiece;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraft.world.level.levelgen.structure.pools.StructureTemplatePool;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager;

/** May this village stand here? Asked once for each village the game wants to build, before any land is made, so the answer never depends on which chunk came first. */
public final class Ground {
    public record Place(RegistryAccess registries, ChunkGenerator generator, BiomeSource biomes, RandomState random, StructureTemplateManager templates, long seed, ChunkPos chunk, LevelHeightAccessor heights, ChunkGeneratorStructureState state) {}

    /** How far away, in chunks, another building may begin and still reach the village: both may be eight chunks from their start. */
    private static final int REACH = 12;
    /** Air between the village's houses and other buildings, in blocks. */
    private static final int GAP = 4;
    /** Share of the columns under the village that may be wrong: lava or water, on land also a cliff. The Nether has no flat land and the game clears a hall there, so it gets more. */
    private static final double WORST = 0.25, WORST_ON_LAND = 0.12;
    private static final int STEP = 6, DROP = 8, STEEP = 5;

    private Ground() {}

    public static boolean fits(Structure structure, StructureStart start, Place p) {
        Holder<Structure> h = p.registries.registryOrThrow(Registries.STRUCTURE).wrapAsHolder(structure);
        boolean water = h.is(Settlements.NEEDS_WATER);
        if ((water || h.is(Settlements.NEEDS_LAND)) && !land(start, p, h.is(Settlements.UNDER_ROOF), water)) return false;
        return !h.is(Settlements.KEEPS_APART) || alone(structure, start, p);
    }

    /** Plans everything that could reach the village, the way the game will, and looks whether a piece of it touches a piece of the village. */
    private static boolean alone(Structure own, StructureStart start, Place p) {
        List<BoundingBox> mine = start.getPieces().stream().map(x -> x.getBoundingBox().inflatedBy(GAP)).toList();
        for (var set : p.state.possibleStructureSets()) {
            var others = new ArrayList<Structure>();
            for (var e : set.value().structures()) if (e.structure().value() != own && !e.structure().is(Settlements.IGNORED)) others.add(e.structure().value());
            if (others.isEmpty()) continue;
            var placement = set.value().placement();
            for (int x = p.chunk.x - REACH; x <= p.chunk.x + REACH; x++) for (int z = p.chunk.z - REACH; z <= p.chunk.z + REACH; z++) {
                if (x == p.chunk.x && z == p.chunk.z && others.size() < set.value().structures().size()) continue; // its own set builds one thing in a chunk
                if (!placement.isStructureChunk(p.state, x, z)) continue;
                for (Structure o : others) {
                    StructureStart s = o.generate(p.registries, p.generator, p.biomes, p.random, p.templates, p.seed, new ChunkPos(x, z), 0, p.heights, o.biomes()::contains);
                    if (s.isValid()) for (var piece : s.getPieces()) for (BoundingBox b : mine) if (b.intersects(piece.getBoundingBox())) return false;
                }
            }
        }
        return true;
    }

    /** Samples the bare land under every piece and counts the columns where a house would drown, hang in the air or be buried. */
    private static boolean land(StructureStart start, Place p, boolean roofed, boolean water) {
        int n = 0, bad = 0, sea = p.generator.getSeaLevel();
        if (water && Math.abs(start.getPieces().getFirst().getBoundingBox().minY() - sea) > 5) return false;
        for (var piece : start.getPieces()) {
            BoundingBox b = piece.getBoundingBox();
            if (b.getXSpan() < 5 && b.getZSpan() < 5) continue;  // people, animals and lamps
            boolean follows = piece instanceof PoolElementStructurePiece e && e.getElement().getProjection() == StructureTemplatePool.Projection.TERRAIN_MATCHING;
            for (int x = Math.ceilDiv(b.minX(), STEP) * STEP; x <= b.maxX(); x += STEP) for (int z = Math.ceilDiv(b.minZ(), STEP) * STEP; z <= b.maxZ(); z += STEP) {
                n++;
                if (roofed) {
                    NoiseColumn c = p.generator.getBaseColumn(x, z, p.heights, p.random);
                    int y = b.minY(), low = Math.max(p.heights.getMinBuildHeight(), y - DROP);
                    while (y > low && c.getBlock(y).isAir()) y--;
                    if (c.getBlock(y).isAir() || !c.getBlock(y).getFluidState().isEmpty()) bad++;
                    continue;
                }
                int top = p.generator.getBaseHeight(x, z, Heightmap.Types.WORLD_SURFACE_WG, p.heights, p.random);
                boolean wet = p.generator.getBaseHeight(x, z, Heightmap.Types.OCEAN_FLOOR_WG, p.heights, p.random) < top;
                if (water ? !wet || top > sea + DROP : wet || !follows && (b.minY() - top > STEEP || top - b.minY() > STEEP + 4)) bad++;
            }
        }
        return bad <= n * (roofed || water ? WORST : WORST_ON_LAND);
    }
}
