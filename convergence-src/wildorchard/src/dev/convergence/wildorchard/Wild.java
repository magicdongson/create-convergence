package dev.convergence.wildorchard;

import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.neoforged.neoforge.event.tick.LevelTickEvent;

/**
 * Rare fruit on ordinary trees. Some comes with new chunks, some buds near players, and a picked one may come back (Regrowth).
 * All three hang it with grow(), which allows no second fruit of the same kind within APART blocks. Planted fruit trees have
 * nothing to do with this: they neither use nor count for that rule.
 */
final class Wild {
    static final int EVERY = 200, APART = 15;
    private static final int DEEP = 28, TRIES = 24, TRIES_LATER = 6;

    /** Runs after the trees and only hangs fruit under leaves that are already there. */
    static final class FruitFeature extends Feature<NoneFeatureConfiguration> {
        FruitFeature() { super(NoneFeatureConfiguration.CODEC); }

        @Override public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> c) {
            // most columns have no leaf over open air, so look at several places of this chunk
            int west = c.origin().getX() & ~15, north = c.origin().getZ() & ~15, most = c.random().nextInt(3) == 0 ? 2 : 1, hung = 0;
            for (int i = 0; i < TRIES && hung < most; i++)
                if (hang(c.level(), west + c.random().nextInt(16), north + c.random().nextInt(16), HangingFruitBlock.RIPE) != null) hung++;
            return hung > 0;
        }
    }

    /** Leaves that belong to a living tree and can carry fruit: not put down by a player and still reached by a log. */
    static Fruit bearing(BlockState leaves) {
        if (!(leaves.getBlock() instanceof LeavesBlock) || leaves.getValue(LeavesBlock.PERSISTENT) || leaves.getValue(LeavesBlock.DISTANCE) >= LeavesBlock.DECAY_DISTANCE) return null;
        return Fruit.on(leaves);
    }

    /** Hangs a fruit under the lowest leaf over open air in this column, if there is one that can carry it. */
    static BlockPos hang(WorldGenLevel level, int x, int z, int age) {
        BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos(x, level.getHeight(Heightmap.Types.MOTION_BLOCKING, x, z), z);
        BlockPos spot = null;
        boolean leafAbove = false;
        for (int i = 0; i < DEEP && p.getY() > level.getMinBuildHeight(); i++, p.move(0, -1, 0)) {
            BlockState s = level.getBlockState(p);
            if (s.isAir()) {
                if (leafAbove) spot = p.immutable();
                leafAbove = false;
            } else if (s.getBlock() instanceof LeavesBlock) leafAbove = bearing(s) != null;
            else if (s.blocksMotion()) break;
            else leafAbove = false;
        }
        return spot != null && grow(level, spot, age) ? spot : null;
    }

    /** Hangs the fruit that belongs to the leaf above this spot. Looks at the neighbourhood only once everything else fits. */
    static boolean grow(WorldGenLevel level, BlockPos spot, int age) {
        Fruit fruit = bearing(level.getBlockState(spot.above()));
        // a fruit nobody can stand under is no use: it needs two blocks of air
        if (fruit == null || !level.isEmptyBlock(spot) || !level.isEmptyBlock(spot.below()) || crowded(level, fruit, spot)) return false;
        return level.setBlock(spot, fruit.hanging.get().defaultBlockState().setValue(HangingFruitBlock.AGE, age), 2);
    }

    /** Whether the same fruit already hangs on an ordinary tree nearby. Chunk sections know which blocks they hold, so nearly all are skipped unseen. */
    static boolean crowded(LevelReader level, Fruit fruit, BlockPos at) {
        BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
        int x0 = at.getX() - APART, x1 = at.getX() + APART, z0 = at.getZ() - APART, z1 = at.getZ() + APART;
        int y0 = Math.max(level.getMinBuildHeight(), at.getY() - APART), y1 = Math.min(level.getMaxBuildHeight() - 1, at.getY() + APART);
        for (int cx = x0 >> 4; cx <= x1 >> 4; cx++) for (int cz = z0 >> 4; cz <= z1 >> 4; cz++) {
            if (!level.hasChunk(cx, cz)) return true;  // cannot tell, so do not grow
            ChunkAccess chunk = level.getChunk(cx, cz);
            for (int sy = y0 >> 4; sy <= y1 >> 4; sy++) {
                var section = chunk.getSection(chunk.getSectionIndexFromSectionY(sy));
                if (section.hasOnlyAir() || !section.maybeHas(s -> s.is(fruit.hanging.get()))) continue;
                int west = SectionPos.sectionToBlockCoord(cx), low = SectionPos.sectionToBlockCoord(sy), north = SectionPos.sectionToBlockCoord(cz);
                for (int y = Math.max(y0, low); y <= Math.min(y1, low + 15); y++)
                    for (int z = Math.max(z0, north); z <= Math.min(z1, north + 15); z++)
                        for (int x = Math.max(x0, west); x <= Math.min(x1, west + 15); x++)
                            if (section.getBlockState(x & 15, y & 15, z & 15).is(fruit.hanging.get()) && at.distSqr(p.set(x, y, z)) <= APART * APART
                                && !level.getBlockState(p.move(0, 1, 0)).is(fruit.leaves.get())) return true;
            }
        }
        return false;
    }

    static void tick(LevelTickEvent.Post e) {
        if (!(e.getLevel() instanceof ServerLevel level) || level.getGameTime() % EVERY != 0) return;
        Regrowth.tick(level);
        int minutes = Config.WILD_MINUTES.get();
        if (minutes == 0 || !level.dimensionType().natural()) return;
        RandomSource random = level.random;
        for (var player : level.players()) {
            if (player.isSpectator() || random.nextInt(minutes * 1200 / EVERY) != 0) continue;
            double way = random.nextDouble() * Math.PI * 2, far = 20 + random.nextInt(29);
            budNear(level, random, BlockPos.containing(player.getX() + Math.cos(way) * far, 0, player.getZ() + Math.sin(way) * far));
        }
    }

    /** A few tries around one column, until one new blossom hangs there. */
    static BlockPos budNear(ServerLevel level, RandomSource random, BlockPos column) {
        for (int i = 0; i < TRIES_LATER; i++) {
            int x = column.getX() + random.nextInt(9) - 4, z = column.getZ() + random.nextInt(9) - 4;
            if (!level.hasChunk(x >> 4, z >> 4)) continue;
            BlockPos hung = hang(level, x, z, 0);
            if (hung != null) return hung;
        }
        return null;
    }

    private Wild() {}
}
