package dev.convergence.wildorchard;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.ArrayList;
import java.util.List;
import java.util.function.BiConsumer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.LevelSimulatedReader;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.configurations.TreeConfiguration;
import net.minecraft.world.level.levelgen.feature.foliageplacers.FoliagePlacer.FoliageAttachment;
import net.minecraft.world.level.levelgen.feature.trunkplacers.TrunkPlacer;
import net.minecraft.world.level.levelgen.feature.trunkplacers.TrunkPlacerType;

/** A trunk that may lean a block or two, with limbs of different length at different heights that each carry a crown of their own. */
public final class OrchardTrunk extends TrunkPlacer {
    /** lean: chance of a step to the side. limbs and reach: from, to. low: height of the lowest limb. rise: chance of a limb to climb with each block. */
    record Shape(float lean, int fewest, int most, int shortest, int longest, int low, float rise) {
        static final MapCodec<Shape> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
            Codec.floatRange(0, 1).fieldOf("lean").forGetter(Shape::lean),
            Codec.intRange(0, 8).fieldOf("fewest_limbs").forGetter(Shape::fewest), Codec.intRange(0, 8).fieldOf("most_limbs").forGetter(Shape::most),
            Codec.intRange(1, 6).fieldOf("shortest_limb").forGetter(Shape::shortest), Codec.intRange(1, 6).fieldOf("longest_limb").forGetter(Shape::longest),
            Codec.intRange(1, 16).fieldOf("lowest_limb").forGetter(Shape::low), Codec.floatRange(0, 1).fieldOf("rise").forGetter(Shape::rise)).apply(i, Shape::new));
    }

    static final MapCodec<OrchardTrunk> CODEC = RecordCodecBuilder.mapCodec(i -> trunkPlacerParts(i).and(Shape.CODEC.forGetter(t -> t.shape)).apply(i, OrchardTrunk::new));
    private final Shape shape;

    OrchardTrunk(int base, int a, int b, Shape shape) {
        super(base, a, b);
        this.shape = shape;
    }

    @Override protected TrunkPlacerType<?> type() { return WildOrchard.TRUNK.get(); }

    @Override public List<FoliageAttachment> placeTrunk(LevelSimulatedReader level, BiConsumer<BlockPos, BlockState> set, RandomSource random, int height, BlockPos foot, TreeConfiguration config) {
        setDirtAt(level, set, random, foot.below(), config);
        List<BlockPos> trunk = new ArrayList<>();
        Direction side = Direction.Plane.HORIZONTAL.getRandomDirection(random);
        // the lowest two blocks stand straight, and so does the top, where the crown sits
        int first = random.nextFloat() < shape.lean && height > 3 ? Mth.nextInt(random, 2, height - 2) : -1;
        int second = first > 0 && height > 7 && random.nextFloat() < shape.lean ? Mth.nextInt(random, 2, height - 2) : -1;
        BlockPos at = foot;
        for (int y = 0; y < height; y++) {
            if (y == first) at = at.relative(side);
            if (y == second && second != first) at = at.relative(random.nextInt(3) == 0 ? side.getClockWise() : side);
            placeLog(level, set, random, at, config);
            trunk.add(at);
            at = at.above();
        }
        List<FoliageAttachment> crowns = new ArrayList<>();
        crowns.add(new FoliageAttachment(at, 0, false));
        int limbs = Mth.nextInt(random, shape.fewest, shape.most), top = height - 2;
        if (top < shape.low) return crowns;
        float turn = random.nextFloat() * Mth.TWO_PI;
        for (int n = 0; n < limbs; n++) {
            float angle = turn + n * 2.4F + (random.nextFloat() - 0.5F) * 1.2F;  // like leaves on a stem: none right above the last
            // the first limb stays low, so that its fruit can be picked from the ground; none towers above the crown
            BlockPos from = trunk.get(n == 0 ? Math.min(top, shape.low + random.nextInt(2)) : Mth.nextInt(random, shape.low, top));
            BlockPos end = limb(level, set, random, config, from, angle, Mth.nextInt(random, shape.shortest, shape.longest), n == 0 ? 1 : Math.min(3, at.getY() - from.getY()));
            if (end != null) crowns.add(new FoliageAttachment(end.above(), random.nextInt(3) == 0 ? 0 : -1, false));
        }
        return crowns;
    }

    private BlockPos limb(LevelSimulatedReader level, BiConsumer<BlockPos, BlockState> set, RandomSource random, TreeConfiguration config, BlockPos from, float angle, int length, int climb) {
        float dx = Mth.cos(angle), dz = Mth.sin(angle), most = Math.max(Math.abs(dx), Math.abs(dz));
        Direction.Axis axis = Math.abs(dx) > Math.abs(dz) ? Direction.Axis.X : Direction.Axis.Z;
        BlockPos last = null;
        int up = 0;
        for (int i = 1; i <= length; i++) {
            if (up < climb && random.nextFloat() < shape.rise) up++;
            BlockPos p = from.offset(Math.round(dx / most * i), up, Math.round(dz / most * i));
            if (!placeLog(level, set, random, p, config, s -> s.trySetValue(RotatedPillarBlock.AXIS, axis))) break;
            last = p;
        }
        return last;
    }
}
