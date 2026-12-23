package dev.convergence.wildorchard;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.neoforged.neoforge.event.tick.LevelTickEvent;

/** Rare fruit on ordinary trees: some comes with new chunks, and now and then one ripens near a player, so old worlds get fruit too. */
final class Wild {
    private static final int EVERY = 200, DEEP = 28, APART = 8, TRIES = 24;

    /** Runs after the trees and only hangs fruit under leaves that are already there. */
    static final class FruitFeature extends Feature<NoneFeatureConfiguration> {
        FruitFeature() { super(NoneFeatureConfiguration.CODEC); }

        @Override public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> c) {
            RandomSource random = c.random();
            // most columns have no leaf over open air, so look at several places of this chunk
            int west = c.origin().getX() & ~15, north = c.origin().getZ() & ~15;
            BlockPos first = null;
            for (int i = 0; i < TRIES && first == null; i++) first = hang(c.level(), random, west + random.nextInt(16), north + random.nextInt(16));
            if (first == null) return false;
            for (int i = random.nextInt(3); i > 0; i--) hang(c.level(), random, first.getX() + random.nextInt(5) - 2, first.getZ() + random.nextInt(5) - 2);
            return true;
        }
    }

    /** The lowest leaf over open air in this column gets a ripe fruit, if its tree can carry one. */
    static BlockPos hang(WorldGenLevel level, RandomSource random, int x, int z) {
        BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos(x, level.getHeight(Heightmap.Types.MOTION_BLOCKING, x, z), z);
        BlockPos spot = null;
        Fruit fruit = null;
        boolean leafAbove = false;
        Fruit above = null;
        for (int i = 0; i < DEEP && p.getY() > level.getMinBuildHeight(); i++, p.move(0, -1, 0)) {
            BlockState s = level.getBlockState(p);
            if (s.isAir()) {
                if (leafAbove && above != null) { spot = p.immutable(); fruit = above; }
                leafAbove = false;
            } else if (s.getBlock() instanceof LeavesBlock) {
                leafAbove = !s.getValue(LeavesBlock.PERSISTENT);
                above = Fruit.on(s);
            } else if (s.blocksMotion()) break;
            else leafAbove = false;
        }
        // a fruit nobody can stand under is no use: it needs two blocks of air
        if (spot == null || !level.getBlockState(spot.below()).isAir()) return null;
        level.setBlock(spot, fruit.hanging.get().defaultBlockState().setValue(HangingFruitBlock.AGE, HangingFruitBlock.RIPE), 2);
        return spot;
    }

    static void tick(LevelTickEvent.Post e) {
        if (!(e.getLevel() instanceof ServerLevel level) || level.getGameTime() % EVERY != 0 || !level.dimensionType().natural()) return;
        int minutes = Config.WILD_MINUTES.get();
        if (minutes == 0) return;
        RandomSource random = level.random;
        for (var player : level.players()) {
            if (player.isSpectator() || random.nextInt(minutes * 1200 / EVERY) != 0) continue;
            double way = random.nextDouble() * Math.PI * 2, far = 20 + random.nextInt(29);
            ripenNear(level, random, BlockPos.containing(player.getX() + Math.cos(way) * far, 0, player.getZ() + Math.sin(way) * far));
        }
    }

    static void ripenNear(ServerLevel level, RandomSource random, BlockPos column) {
        if (!level.isAreaLoaded(column, APART)) return;
        int top = level.getHeight(Heightmap.Types.MOTION_BLOCKING, column.getX(), column.getZ());
        for (BlockPos p : BlockPos.betweenClosed(column.getX() - APART, top - 12, column.getZ() - APART, column.getX() + APART, top + 4, column.getZ() + APART))
            if (level.getBlockState(p).getBlock() instanceof HangingFruitBlock) return;
        hang(level, random, column.getX(), column.getZ());
    }

    private Wild() {}
}
