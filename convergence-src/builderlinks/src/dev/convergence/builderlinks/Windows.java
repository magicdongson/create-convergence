package dev.convergence.builderlinks;

import com.kruf.createcopycatcasing.copycat.ICopycatEncasedBlock;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.IronBarsBlock;
import net.minecraft.world.level.block.PipeBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import xfacthd.framedblocks.api.block.IFramedBlock;
import xfacthd.framedblocks.api.block.blockentity.FramedBlockEntity;
import xfacthd.framedblocks.api.block.blockentity.IFramedDoubleBlockEntity;
import xfacthd.framedblocks.common.block.IFramedDoubleBlock;

/** Framed glass as a window: which glass stands there, moved how far, and what the framed shape leaves of it. For weather on the glass. */
public final class Windows {
    /** One shape with glass on it. @param cells what is left of the glass, each a set of planes that all have to hold; null for all of it */
    public record Pane(BlockState glass, double x, double z, List<List<ThinQuads.Plane>> cells) {}

    /** The planes of shapes without a hollow, found when their model is first drawn. */
    static final Map<BlockState, List<ThinQuads.Plane>> PLANES = new ConcurrentHashMap<>();
    /** A slope of whole glass is many small boxes here: better no film than steps. */
    private static final int MANY = 4;

    public static void learn(BlockState shape, List<ThinQuads.Plane> planes) { if (!planes.isEmpty()) PLANES.put(shape, planes); }

    public static boolean framed(BlockState s) { return s.getBlock() instanceof IFramedBlock || s.getBlock() instanceof ICopycatEncasedBlock; }

    /** @return the glass of one shape, or null when there is none. @param camo the pane or the glass on it */
    public static Pane pane(BlockState shape, BlockState camo) {
        if (camo == null) return null;
        if (shape.getBlock() instanceof IronBarsBlock) {
            if (!(camo.getBlock() instanceof IronBarsBlock)) return null;
            BlockState s = camo;
            for (Direction d : Direction.Plane.HORIZONTAL) { var p = PipeBlock.PROPERTY_BY_DIRECTION.get(d); s = s.setValue(p, shape.getValue(p)); }
            return new Pane(s, 0, 0, null);
        }
        boolean thin = camo.getBlock() instanceof IronBarsBlock;
        if (thin && !Thin.chunky(shape) || !thin && !PaneCamo.glass(camo)) return null;
        List<ThinQuads.Plane> planes = PLANES.getOrDefault(shape, List.of());
        List<List<ThinQuads.Plane>> cells = new ArrayList<>();
        if (!planes.isEmpty()) cells.add(planes);
        else {
            List<AABB> boxes = thin ? Thin.room(shape, mask(camo)).boxes() : Thin.full(shape).toAabbs();
            if (boxes.isEmpty() || !thin && boxes.size() > MANY) return null;
            for (AABB b : boxes) cells.add(ThinQuads.within(b));
        }
        boolean whole = cells.size() == 1 && cells.getFirst().stream().allMatch(ThinQuads.Plane::edge);
        return new Pane(camo, thin ? Thin.shift(shape, Direction.Axis.X) : 0, thin ? Thin.shift(shape, Direction.Axis.Z) : 0, whole ? null : cells);
    }

    private static int mask(BlockState pane) {
        int m = 0;
        for (Direction d : Direction.Plane.HORIZONTAL) if (pane.getValue(PipeBlock.PROPERTY_BY_DIRECTION.get(d))) m |= 1 << d.get2DDataValue();
        return m;
    }

    static Pane pane(SlabPanes.Slot s) {
        List<List<ThinQuads.Plane>> cells = new ArrayList<>();
        for (AABB b : s.boxes()) cells.add(ThinQuads.within(b));
        return new Pane(s.state(), 0, 0, cells);
    }

    /** The first glass of the framed block here; the other half is added to it when it stands in the same place. */
    public static Pane at(BlockAndTintGetter level, BlockPos pos, BlockState here) {
        if (!framed(here)) {
            SlabPanes.Slot s = !Thin.SLOTS || here.isAir() || here.getBlock() instanceof IronBarsBlock ? null : SlabPanes.at(level, pos);
            return s == null ? null : pane(s);
        }
        FramedBlockEntity be = Thin.at(level, pos);
        if (be == null) return null;
        List<Thin.Part> parts = Thin.parts(be);
        BlockState[] shapes = {be.getBlockState(), null};
        BlockState[] looks = {be.getCamo().getContent().getAppearanceState(), null};
        if (be instanceof IFramedDoubleBlockEntity two && be.getBlockState().getBlock() instanceof IFramedDoubleBlock block) {
            var pair = block.getCache(be.getBlockState()).getBlockPair();
            shapes = new BlockState[] {pair.getA(), pair.getB()};
            looks[1] = two.getCamoTwo().getContent().getAppearanceState();
        }
        Pane out = null;
        for (int i = 0; i < 2; i++) {
            if (shapes[i] == null) continue;
            Thin.Part part = parts == null ? null : parts.get(i);
            BlockState camo = part == null || part.pane() == null ? looks[i] : part.thin() ? Thin.state(part.pane(), Thin.mask(level, pos, parts, part))
                    : shapes[i].getBlock() instanceof IronBarsBlock ? part.pane().defaultBlockState() : looks[i];
            Pane p = pane(shapes[i], camo);
            if (p == null) continue;
            if (out == null) out = p;
            else if (out.glass == p.glass && out.x == p.x && out.z == p.z && out.cells != null && p.cells != null) {
                List<List<ThinQuads.Plane>> both = new ArrayList<>(out.cells);
                both.addAll(p.cells);
                out = new Pane(out.glass, out.x, out.z, both);
            }
        }
        return out;
    }

    /** What weather sees at a place: the glass on a framed block, or the block itself. */
    public static BlockState seen(BlockAndTintGetter level, BlockPos pos, BlockState here) {
        Pane p = at(level, pos, here);
        return p == null ? here : p.glass;
    }

    /**
     * Whether a window ends here although glass stands next door: the shapes around the two panes leave nothing of them where they would meet. The glass has a border there.
     * @param edges 1 above, 2 below, 4 clockwise and 8 counter-clockwise of the side
     */
    public static int ends(BlockAndTintGetter level, BlockPos pos, Direction side, int edges) {
        Pane mine = at(level, pos, level.getBlockState(pos));
        for (int i = 0; i < 4; i++) {
            if ((edges & 1 << i) != 0) continue;
            Direction d = i == 0 ? Direction.UP : i == 1 ? Direction.DOWN : i == 2 ? side.getClockWise() : side.getCounterClockWise();
            BlockPos n = pos.relative(d);
            Pane other = at(level, n, level.getBlockState(n));
            if ((mine == null || mine.cells == null) && (other == null || other.cells == null)) continue;
            boolean here = false, both = false;
            for (int k = 1; k < 16; k += 2) {
                float a = k / 16F, x = .5F, y = .5F, z = .5F;
                if (d.getAxis().isVertical()) { y = d == Direction.UP ? 1 : 0; if (side.getAxis() == Direction.Axis.X) z = a; else x = a; }
                else { y = a; if (d.getAxis() == Direction.Axis.X) x = d == Direction.EAST ? 1 : 0; else z = d == Direction.SOUTH ? 1 : 0; }
                if (!leaves(mine, x, y, z)) continue;
                here = true; both |= leaves(other, x - d.getStepX(), y - d.getStepY(), z - d.getStepZ());
            }
            if (here && !both) edges |= 1 << i;
        }
        return edges;
    }

    private static boolean leaves(Pane pane, float x, float y, float z) {
        if (pane == null || pane.cells == null) return true;
        float[] v = {x + (float) pane.x, y, z + (float) pane.z};
        for (List<ThinQuads.Plane> cell : pane.cells) { boolean in = true; for (ThinQuads.Plane p : cell) in &= off(p, v) < .01F; if (in) return true; }
        return false;
    }

    /**
     * Cuts a face to what is left of the glass.
     * @param face corners, the first three numbers of each are the place in the block, already moved; the rest is blended
     * @return faces of four corners each
     */
    public static List<float[][]> cut(Pane pane, float[][] face, Direction side) {
        if (pane.cells == null) return List.<float[][]>of(face);
        List<float[][]> out = new ArrayList<>();
        cells:
        for (List<ThinQuads.Plane> cell : pane.cells) {
            float[][] v = face;
            for (ThinQuads.Plane p : cell) {
                if (Math.abs(p.nx() * side.getStepX() + p.ny() * side.getStepY() + p.nz() * side.getStepZ()) > 0.99F) {
                    // the film lies a little before the glass, so also a little outside of the shape
                    if (off(p, v[0]) > 0.02F) continue cells;
                    continue;
                }
                // a face ends at the border of its block by itself, and a cut there leaves a fine gap to the next block
                if (p.edge() && pane.x == 0 && pane.z == 0) continue;
                v = clip(v, p);
                if (v.length < 3) continue cells;
            }
            for (int i = 1; i + 1 < v.length; i += 2) out.add(new float[][] {v[0], v[i], v[i + 1], v[Math.min(i + 2, v.length - 1)]});
        }
        return out;
    }

    private static float off(ThinQuads.Plane p, float[] v) { return p.nx() * v[0] + p.ny() * v[1] + p.nz() * v[2] - p.d(); }

    private static float[][] clip(float[][] in, ThinQuads.Plane p) {
        List<float[]> out = new ArrayList<>(in.length + 1);
        for (int i = 0; i < in.length; i++) {
            float[] a = in[i], b = in[(i + 1) % in.length];
            float da = off(p, a), db = off(p, b);
            if (da <= 1e-5F) out.add(a);
            if (da > 1e-5F && db < -1e-5F || da < -1e-5F && db > 1e-5F) {
                float t = da / (da - db);
                float[] m = new float[a.length];
                for (int k = 0; k < m.length; k++) m[k] = a[k] + (b[k] - a[k]) * t;
                out.add(m);
            }
        }
        return out.toArray(float[][]::new);
    }

    private Windows() {}
}
