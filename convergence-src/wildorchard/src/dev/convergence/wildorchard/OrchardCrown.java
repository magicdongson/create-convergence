package dev.convergence.wildorchard;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.ArrayDeque;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.util.valueproviders.IntProvider;
import net.minecraft.world.level.LevelSimulatedReader;
import net.minecraft.world.level.levelgen.feature.TreeFeature;
import net.minecraft.world.level.levelgen.feature.configurations.TreeConfiguration;
import net.minecraft.world.level.levelgen.feature.foliageplacers.FoliagePlacer;
import net.minecraft.world.level.levelgen.feature.foliageplacers.FoliagePlacerType;

/** An uneven crown: an egg with its own width each way, not quite centred, with dents and bumps. It only keeps leaves that hang together and
 *  are near enough to wood, so none of it decays. */
public final class OrchardCrown extends FoliagePlacer {
    static final MapCodec<OrchardCrown> CODEC = RecordCodecBuilder.mapCodec(i -> foliagePlacerParts(i).and(i.group(
        Codec.intRange(2, 16).fieldOf("height").forGetter(c -> c.height),
        Codec.floatRange(-1, 1).fieldOf("taper").forGetter(c -> c.taper),
        Codec.floatRange(0, 1).fieldOf("uneven").forGetter(c -> c.uneven))).apply(i, OrchardCrown::new));
    /** Leaves decay at 7 blocks from wood. */
    private static final int FAR = 5;
    private final int height;
    private final float taper, uneven;

    OrchardCrown(IntProvider radius, IntProvider offset, int height, float taper, float uneven) {
        super(radius, offset);
        this.height = height;
        this.taper = taper;
        this.uneven = uneven;
    }

    @Override protected FoliagePlacerType<?> type() { return WildOrchard.CROWN.get(); }
    @Override public int foliageHeight(RandomSource random, int tree, TreeConfiguration config) { return height; }
    @Override protected boolean shouldSkipLocation(RandomSource random, int x, int y, int z, int range, boolean large) { return false; }

    @Override protected void createFoliage(LevelSimulatedReader level, FoliageSetter set, RandomSource random, TreeConfiguration config, int tree, FoliageAttachment at, int tall, int radius, int offset) {
        float r = Math.max(1, radius + at.radiusOffset()) + 0.3F, size = r / (radius + 0.3F);
        float rx = r + (random.nextFloat() - 0.4F) * uneven, rz = r + (random.nextFloat() - 0.4F) * uneven;
        float ry = Math.max(1.3F, tall * size / 2F + (random.nextFloat() - 0.5F) * uneven);
        float cx = (random.nextFloat() - 0.5F) * uneven, cz = (random.nextFloat() - 0.5F) * uneven, cy = Math.max(0, offset * size) + 0.5F - ry;
        float px = random.nextFloat() * Mth.TWO_PI, py = random.nextFloat() * Mth.TWO_PI, pz = random.nextFloat() * Mth.TWO_PI;
        long grain = random.nextLong();

        BlockPos start = at.pos();
        Map<BlockPos, Integer> seen = new HashMap<>();
        ArrayDeque<BlockPos> next = new ArrayDeque<>();
        seen.put(start, 1);
        next.add(start);
        while (!next.isEmpty()) {
            BlockPos p = next.poll();
            int away = seen.get(p);
            if (away > 0) tryPlaceLeaf(level, set, random, config, p);
            for (Direction d : Direction.values()) {
                BlockPos q = p.relative(d);
                boolean wood = level.isStateAtPosition(q, s -> s.is(BlockTags.LOGS));
                int far = wood ? 0 : away + 1;
                if (far > FAR || seen.getOrDefault(q, 99) <= far) continue;
                float x = q.getX() - start.getX() - cx, y = (q.getY() - start.getY() - cy) / ry, z = q.getZ() - start.getZ() - cz;
                float wide = Math.max(0.4F, 1 - taper * y), edge = x * x / (rx * rx * wide * wide) + z * z / (rz * rz * wide * wide) + y * y;
                float bumps = Mth.sin(x * 1.3F + px) + Mth.sin(q.getY() * 1.1F + py) + Mth.sin(z * 1.3F + pz);
                float leaf = RandomSource.create(q.asLong() * 31 ^ grain).nextFloat() - 0.5F;
                if (edge > 1 + uneven * (bumps * 0.16F + leaf * 0.5F)) continue;
                if (!wood && !TreeFeature.validTreePos(level, q)) continue;
                seen.put(q.immutable(), far);
                if (wood) next.addFirst(q); else next.add(q);
            }
        }
    }
}
