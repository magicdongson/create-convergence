package dev.convergence.builderlinks;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.client.model.data.ModelData;
import net.neoforged.neoforge.client.model.data.ModelProperty;

/** Draws the pane of a thin part: the pane's own model, cut along the faces of the framed shape. */
public final class ThinQuads {
    /** @param pane the pane with its arms, data what its own model gets, over and under: whether the pane goes on there,
     *  glass: where the same pane is around this shape, in this block and in framed ones next door,
     *  sides: a bit for each framed block next door that has it. Its picture has no rim there, also where that block is only partly glass */
    public record Look(BlockState pane, int mask, ModelData data, boolean over, boolean under, List<AABB> glass, int sides) {}
    public static final ModelProperty<Look> LOOK = new ModelProperty<>();

    /** Everything on one side of a plane: nx*x + ny*y + nz*z <= d. */
    public record Plane(float nx, float ny, float nz, float d) {
        double off(V v) { return nx * v.x + ny * v.y + nz * v.z - d; }
        boolean edge() { return Math.max(Math.abs(nx), Math.max(Math.abs(ny), Math.abs(nz))) > 0.9999F && (Math.abs(d) < 1e-3 || Math.abs(d - 1) < 1e-3); }
    }

    /** One vertex. The rest of it is taken over from the quad. */
    private record V(double x, double y, double z, double u, double v) {
        V to(V o, double t) { return new V(x + (o.x - x) * t, y + (o.y - y) * t, z + (o.z - z) * t, u + (o.u - u) * t, v + (o.v - v) * t); }
    }

    public static Look look(BlockAndTintGetter level, BlockPos pos, BlockState shape, Block pane) {
        var be = Thin.at(level, pos);
        var parts = Thin.parts(be);
        Thin.Part mine = new Thin.Part(shape, pane);
        if (parts == null) parts = List.of(mine);
        else for (var p : parts) if (p.shape() == shape) mine = p;
        if (mine.pane() == null) return null;
        int mask = Thin.mask(level, pos, parts, mine);
        BlockState s = Thin.state(pane, mask);
        var full = Thin.full(shape);
        List<AABB> glass = new ArrayList<>();
        int sides = around(level, pos, pane, glass);
        for (var p : parts) if (p != mine && p.pane() == pane && p.thin()) glass.addAll(Thin.full(p.shape()).toAabbs());
        return new Look(s, mask, model(s).getModelData(level, pos, s, ModelData.EMPTY),
                full.max(Direction.Axis.Y) > 0.999 && goesOn(level, pos.above(), pane, false), full.min(Direction.Axis.Y) < 0.001 && goesOn(level, pos.below(), pane, true), glass, sides);
    }

    /** The same for a pane in a slab. */
    static Look look(BlockAndTintGetter level, BlockPos pos, SlabPanes.Slot slot, ModelData data) {
        BlockState s = slot.state();
        List<AABB> glass = new ArrayList<>();
        int mask = 0, sides = around(level, pos, s.getBlock(), glass);
        for (Direction d : Direction.Plane.HORIZONTAL) if (s.getValue(net.minecraft.world.level.block.PipeBlock.PROPERTY_BY_DIRECTION.get(d))) mask |= 1 << d.get2DDataValue();
        return new Look(s, mask, data, SlabPanes.reaches(slot, Direction.UP) && goesOn(level, pos.above(), s.getBlock(), false), SlabPanes.reaches(slot, Direction.DOWN) && goesOn(level, pos.below(), s.getBlock(), true), glass, sides);
    }

    private static int around(BlockAndTintGetter level, BlockPos pos, Block pane, List<AABB> glass) {
        int sides = 0;
        for (Direction d : Direction.values()) {
            if (Thin.SLOTS && SlabPanes.at(level, pos.relative(d)) instanceof SlabPanes.Slot o && o.state().is(pane) && SlabPanes.reaches(o, d.getOpposite())) {
                sides |= 1 << d.get3DDataValue();
                for (AABB b : o.boxes()) glass.add(b.move(d.getStepX(), d.getStepY(), d.getStepZ()));
            }
            var next = Thin.parts(Thin.at(level, pos.relative(d)));
            if (next != null) for (var p : next) if (p.pane() == pane && p.thin() && meets(p.shape(), d.getOpposite())) {
                sides |= 1 << d.get3DDataValue();
                for (AABB b : Thin.full(p.shape()).toAabbs()) glass.add(b.move(d.getStepX(), d.getStepY(), d.getStepZ()));
            }
        }
        return sides;
    }

    private static boolean meets(BlockState shape, Direction d) {
        if (d.getAxis().isHorizontal()) return Thin.reaches(shape, d);
        return d == Direction.UP ? Thin.full(shape).max(Direction.Axis.Y) > 0.999 : Thin.full(shape).min(Direction.Axis.Y) < 0.001;
    }

    private static boolean goesOn(BlockAndTintGetter level, BlockPos n, Block pane, boolean top) {
        if (level.getBlockState(n).is(pane)) return true;
        if (Thin.SLOTS && SlabPanes.at(level, n) instanceof SlabPanes.Slot o && o.state().is(pane) && SlabPanes.reaches(o, top ? Direction.UP : Direction.DOWN)) return true;
        var parts = Thin.parts(Thin.at(level, n));
        if (parts != null) for (var p : parts) if (p.pane() == pane && p.thin() && (top ? Thin.full(p.shape()).max(Direction.Axis.Y) > 0.999 : Thin.full(p.shape()).min(Direction.Axis.Y) < 0.001)) return true;
        return false;
    }

    public static BakedModel model(BlockState s) { return Minecraft.getInstance().getBlockRenderer().getBlockModel(s); }

    /** The planes that a framed shape lies within, from its own faces; empty when it has a hollow, as stairs do. */
    public static List<Plane> planes(List<BakedQuad> quads) {
        List<Plane> out = new ArrayList<>();
        List<V> all = new ArrayList<>();
        for (BakedQuad q : quads) {
            List<V> v = read(q, 0, 0);
            all.addAll(v);
            double ax = v.get(2).x - v.get(0).x, ay = v.get(2).y - v.get(0).y, az = v.get(2).z - v.get(0).z, bx = v.get(3).x - v.get(1).x, by = v.get(3).y - v.get(1).y, bz = v.get(3).z - v.get(1).z;
            double x = ay * bz - az * by, y = az * bx - ax * bz, z = ax * by - ay * bx, l = Math.sqrt(x * x + y * y + z * z);
            if (l < 1e-6) continue;
            x /= l; y /= l; z /= l;
            Plane p = new Plane((float) x, (float) y, (float) z, (float) (x * v.get(0).x + y * v.get(0).y + z * v.get(0).z));
            boolean known = false;
            for (Plane o : out) known |= o.nx * p.nx + o.ny * p.ny + o.nz * p.nz > 0.9999 && Math.abs(o.d - p.d) < 1e-3;
            if (!known) out.add(p);
        }
        if (out.size() < 4) return List.of();
        for (Plane p : out) for (V v : all) if (p.off(v) > 2e-3) return List.of();
        return out;
    }

    public static List<BakedQuad> quads(Look look, BlockState shape, List<Plane> planes, RandomSource rand, RenderType layer) {
        Thin.Room room = planes.isEmpty() ? Thin.room(shape, look.mask) : new Thin.Room(List.of(), false);
        return quads(look, Thin.shift(shape, Direction.Axis.X), Thin.shift(shape, Direction.Axis.Z), planes, room.boxes(), room.tight(), Thin.uncut(shape, look.mask).toAabbs(), rand, layer);
    }

    /** @param boxes what is left of the block for the pane when there are no planes, whole the pane before it is cut */
    static List<BakedQuad> quads(Look look, double sx, double sz, List<Plane> planes, List<AABB> boxes, boolean tight, List<AABB> whole, RandomSource rand, RenderType layer) {
        BakedModel model = ClientLinks.WEATHER ? Films.bare(model(look.pane)) : model(look.pane);
        if (layer != null && !model.getRenderTypes(look.pane, rand, look.data).contains(layer)) return List.of();
        List<BakedQuad> out = new ArrayList<>();
        BakedQuad edge = model.getQuads(look.pane, Direction.UP, rand, look.data, layer).stream().findFirst().orElse(null);
        if (edge == null) for (BakedQuad q : model.getQuads(look.pane, null, rand, look.data, layer)) if (q.getDirection() == Direction.UP) edge = q;
        for (int i = -1; i < 6; i++) for (BakedQuad q : model.getQuads(look.pane, i < 0 ? null : Direction.from3DDataValue(i), rand, look.data, layer)) {
            Direction d = q.getDirection();
            List<V> v = read(q, 0, 0);
            if (d == Direction.UP && look.over || d == Direction.DOWN && look.under || d.getAxis().isHorizontal() && (look.mask & 1 << d.get2DDataValue()) != 0 && at(v, d)) continue;
            v = read(q, sx, sz);
            // the two large faces get a rim along each cut, as a pane has it along its sides
            TextureAtlasSprite rim = edge != null && d.getAxis().isHorizontal() && q.getSprite() != edge.getSprite() ? model.getParticleIcon(look.data) : null;
            if (boxes.isEmpty()) face(out, q, rim, d, clip(v, planes, null), planes, null, null, look.glass, look.sides, null);
            else for (AABB b : boxes) face(out, q, rim, d, clip(v, within(b), null), within(b), boxes, b, look.glass, look.sides, tight ? whole : null);
        }
        if (edge == null) edge = model.getQuads(look.pane, null, rand, look.data, layer).stream().findFirst().orElse(null);
        if (edge == null) return out;
        // the new faces where the shape cut the pane
        for (AABB arm : whole) {
            if (boxes.isEmpty()) { for (Plane p : planes) if (!p.edge()) cap(out, edge, arm, p, planes, null, null, null); }
            else for (AABB b : boxes) for (Plane p : within(b)) if (!p.edge()) cap(out, edge, arm, p, within(b), boxes, b, tight ? whole : null);
        }
        return out;
    }

    private static final double RIM = 2 / 16D;

    /** One face of the glass and the rim where the shape cuts it. There is no rim where the glass goes on, in another box of the shape or in the other half. */
    private static void face(List<BakedQuad> out, BakedQuad q, TextureAtlasSprite rim, Direction d, List<V> glass, List<Plane> planes, List<AABB> boxes, AABB mine, List<AABB> around, int sides, List<AABB> whole) {
        if (rim != null) for (Plane p : planes) {
            if (glass.size() < 3) return;
            // the part of the plane's direction that lies in the face
            double n = d.getAxis() == Direction.Axis.X ? Math.hypot(p.ny, p.nz) : Math.hypot(p.nx, p.ny);
            if (n < 0.2 || p.edge() && (sides & 1 << Direction.getNearest(p.nx, p.ny, p.nz).get3DDataValue()) == 0) continue;
            Plane in = new Plane(p.nx, p.ny, p.nz, (float) (p.d - RIM * n)), back = new Plane(-in.nx, -in.ny, -in.nz, -in.d);
            List<V> strip = clip(glass, List.of(back), null);
            if (strip.size() < 3 || area(strip) < 1e-7) continue;
            if (whole != null && !cuts(strip, p, d, whole)) continue;
            List<List<V>> open = new ArrayList<>(List.of(strip)), shut = new ArrayList<>();
            List<AABB> on = new ArrayList<>();
            if (boxes != null) for (AABB b : boxes) if (b != mine && touches(p, b)) on.add(deep(b, d));
            for (AABB b : around) if (beyond(strip, p, n, deep(b, d))) on.add(deep(b, d));
            for (AABB b : on) {
                List<List<V>> next = new ArrayList<>();
                for (List<V> o : open) { outside(o, b, p, next); shut.add(clip(o, beside(b, p), null)); }
                open = next;
            }
            glass = clip(glass, List.of(in), null);
            for (List<V> o : shut) quarters(out, q, o);
            for (List<V> o : open) rim(out, q, rim, p, n, o);
        }
        if (rim != null) quarters(out, q, glass); else write(out, q, glass);
    }

    /** Joined glass has a picture of its own for each quarter of a face. Continuity finds the quarters of a rectangle, but gives up on a slanted side, so they are cut here. */
    private static void quarters(List<BakedQuad> out, BakedQuad q, List<V> face) {
        TextureAtlasSprite s = q.getSprite();
        double u = (s.getU0() + s.getU1()) / 2D, v = (s.getV0() + s.getV1()) / 2D, eu = (s.getU1() - s.getU0()) * 2e-4, ev = (s.getV1() - s.getV0()) * 2e-4;
        for (int i = -1; i < 2; i += 2) for (int j = -1; j < 2; j += 2) {
            List<V> part = half(half(face, true, u, i), false, v, j), in = new ArrayList<>(part.size());
            // a hair off the middle, or rounding puts a corner into the next quarter
            for (V a : part) in.add(new V(a.x, a.y, a.z, i < 0 ? Math.min(a.u, u - eu) : Math.max(a.u, u + eu), j < 0 ? Math.min(a.v, v - ev) : Math.max(a.v, v + ev)));
            write(out, q, in);
        }
    }

    /** The part of a face on one side of a line in its picture. */
    private static List<V> half(List<V> in, boolean u, double at, int side) {
        List<V> out = new ArrayList<>(in.size() + 1);
        for (int i = 0; i < in.size(); i++) {
            V a = in.get(i), b = in.get((i + 1) % in.size());
            double da = ((u ? a.u : a.v) - at) * side, db = ((u ? b.u : b.v) - at) * side;
            if (da >= 0) out.add(a);
            if (da > 0 && db < 0 || da < 0 && db > 0) out.add(a.to(b, da / (da - db)));
        }
        return out;
    }

    /** The sides of a box that do not face the plane. */
    private static List<Plane> beside(AABB b, Plane p) {
        List<Plane> out = new ArrayList<>();
        for (Plane s : within(b)) if (Math.abs(s.nx * p.nx + s.ny * p.ny + s.nz * p.nz) <= 0.5) out.add(s);
        return out;
    }

    /** Panes stand at different depths in their shapes, which does not matter for where one goes on. */
    private static AABB deep(AABB b, Direction d) { return d.getAxis() == Direction.Axis.X ? new AABB(-1, b.minY, b.minZ, 2, b.maxY, b.maxZ) : new AABB(b.minX, b.minY, -1, b.maxX, b.maxY, 2); }

    /** Whether any of the strip has the box right behind it, across the plane. */
    private static boolean beyond(List<V> strip, Plane p, double n, AABB b) {
        List<V> there = new ArrayList<>(strip.size());
        double out = RIM * 1.5 / n;
        for (V v : strip) there.add(new V(v.x + p.nx * out, v.y + p.ny * out, v.z + p.nz * out, 0, 0));
        there = clip(there, within(b), null);
        return there.size() > 2 && area(there) > 1e-5;
    }

    /** Set in a vertex where nothing else is: this quad is a rim as it is, and is not to be joined. */
    static final int RIM_MARK = 1 << 24;

    static boolean isRim(BakedQuad q) { return (q.getVertices()[7] & RIM_MARK) != 0; }

    /** The rim is the left side of the glass that is not joined, two pixels wide, laid along the cut. */
    private static void rim(List<BakedQuad> out, BakedQuad q, TextureAtlasSprite s, Plane p, double n, List<V> strip) {
        boolean up = Math.abs(p.ny) < 0.7;
        List<V> v = new ArrayList<>(strip.size());
        for (V a : strip) {
            double along = up ? 1 - a.y : q.getDirection().getAxis() == Direction.Axis.X ? a.z : a.x;
            // the ends of the picture belong to the corners
            v.add(new V(a.x, a.y, a.z, s.getU((float) Math.clamp(-p.off(a) / n, 0.002, RIM - 0.002)), s.getV((float) Math.clamp(along, RIM, 1 - RIM))));
        }
        int from = out.size();
        write(out, new BakedQuad(q.getVertices(), q.getTintIndex(), q.getDirection(), s, q.isShade()), v);
        for (int i = from; i < out.size(); i++) for (int k = 7; k < 32; k += 8) out.get(i).getVertices()[k] |= RIM_MARK;
    }

    /** The rims of all panes in this block, without the model of the block. */
    static List<Rim> rims(BlockAndTintGetter level, BlockPos pos, BlockState here, RandomSource rand) {
        List<Rim> out = new ArrayList<>();
        if (!Windows.framed(here)) {
            SlabPanes.Slot slot = Thin.SLOTS ? SlabPanes.at(level, pos) : null;
            if (slot == null) return out;
            Look look = look(level, pos, slot, model(slot.state()).getModelData(level, pos, slot.state(), ModelData.EMPTY));
            return rims(quads(look, 0, 0, List.of(), slot.boxes(), false, Thin.arms(look.mask).toAabbs(), rand, null));
        }
        var parts = Thin.parts(Thin.at(level, pos));
        if (parts != null) for (var p : parts) if (p.thin()) {
            Look look = look(level, pos, p.shape(), p.pane());
            if (look != null) out.addAll(rims(quads(look, p.shape(), Windows.PLANES.getOrDefault(p.shape(), List.of()), rand, null)));
        }
        return out;
    }

    /** A rim: the side of the glass it is on, and its corners: the place in the block and how far from the cut. */
    record Rim(Direction side, float[][] corners) {}

    static List<Rim> rims(List<BakedQuad> quads) {
        List<Rim> out = new ArrayList<>();
        for (BakedQuad q : quads) {
            if (!isRim(q)) continue;
            TextureAtlasSprite s = q.getSprite();
            int[] d = q.getVertices();
            int n = d.length / 4;
            float[][] c = new float[4][];
            for (int i = 0; i < 4; i++) c[i] = new float[] {f(d[i * n]), f(d[i * n + 1]), f(d[i * n + 2]), (f(d[i * n + 4]) - s.getU0()) / (s.getU1() - s.getU0())};
            out.add(new Rim(q.getDirection(), c));
        }
        return out;
    }

    /** Whether this face lies on the side of the block that it looks at. */
    private static boolean at(List<V> v, Direction d) {
        double k = d.getAxisDirection() == Direction.AxisDirection.POSITIVE ? 1 : 0;
        for (V p : v) if (Math.abs((d.getAxis() == Direction.Axis.X ? p.x : p.z) - k) > 1e-3) return false;
        return true;
    }

    static List<Plane> within(AABB b) {
        return List.of(new Plane(-1, 0, 0, (float) -b.minX), new Plane(1, 0, 0, (float) b.maxX), new Plane(0, -1, 0, (float) -b.minY), new Plane(0, 1, 0, (float) b.maxY), new Plane(0, 0, -1, (float) -b.minZ), new Plane(0, 0, 1, (float) b.maxZ));
    }

    private static List<V> clip(List<V> in, List<Plane> planes, Plane but) {
        for (Plane p : planes) {
            if (p == but || in.isEmpty()) continue;
            List<V> out = new ArrayList<>(in.size() + 1);
            for (int i = 0; i < in.size(); i++) {
                V a = in.get(i), b = in.get((i + 1) % in.size());
                double da = p.off(a), db = p.off(b);
                if (da <= 1e-5) out.add(a);
                if (da > 1e-5 && db < -1e-5 || da < -1e-5 && db > 1e-5) out.add(a.to(b, da / (da - db)));
            }
            in = out;
        }
        return in;
    }

    private static void cap(List<BakedQuad> out, BakedQuad edge, AABB arm, Plane p, List<Plane> planes, List<AABB> boxes, AABB mine, List<AABB> whole) {
        // two directions along the plane, u x v = n
        double ux, uy, uz;
        if (Math.abs(p.ny) > 0.9) { ux = 1; uy = -p.nx / p.ny; uz = 0; } else { double l = Math.hypot(p.nx, p.nz); ux = p.nz / l; uy = 0; uz = -p.nx / l; }
        double l = Math.sqrt(ux * ux + uy * uy + uz * uz); ux /= l; uy /= l; uz /= l;
        double vx = p.ny * uz - p.nz * uy, vy = p.nz * ux - p.nx * uz, vz = p.nx * uy - p.ny * ux;
        double cx = p.nx * p.d, cy = p.ny * p.d, cz = p.nz * p.d;
        List<V> v = new ArrayList<>(4);
        for (int[] k : new int[][] {{-4, -4}, {4, -4}, {4, 4}, {-4, 4}}) v.add(new V(cx + ux * k[0] + vx * k[1], cy + uy * k[0] + vy * k[1], cz + uz * k[0] + vz * k[1], 0, 0));
        v = clip(clip(v, planes, p), within(arm), null);
        if (v.size() < 3 || whole != null && !cuts(v, p, null, whole)) return;
        if (boxes != null) { // a face against another box of the same shape is no face
            List<List<V>> open = List.of(v);
            for (AABB b : boxes) {
                if (b == mine || !touches(p, b)) continue;
                List<List<V>> next = new ArrayList<>();
                for (List<V> o : open) outside(o, b, p, next);
                open = next;
            }
            for (List<V> o : open) paint(out, edge, arm, p, o);
        } else paint(out, edge, arm, p, v);
    }

    /** Whether the pane went on behind this plane before it was cut. @param d the face this lies on, which is a side of the pane */
    private static boolean cuts(List<V> face, Plane p, Direction d, List<AABB> whole) {
        double x = 0, y = 0, z = 0;
        double k = face.size(), out = d == null ? 0.004 : RIM + 0.004;
        for (V v : face) { x += v.x / k; y += v.y / k; z += v.z / k; }
        // a rim starts at the plane and lies before it
        x += p.nx * out; y += p.ny * out; z += p.nz * out;
        if (d != null) { x -= d.getStepX() * 0.004; z -= d.getStepZ() * 0.004; }
        for (AABB b : whole) if (b.contains(x, y, z)) return true;
        return false;
    }

    private static boolean touches(Plane p, AABB b) {
        double lo = p.nx != 0 ? b.minX : p.ny != 0 ? b.minY : b.minZ, hi = p.nx != 0 ? b.maxX : p.ny != 0 ? b.maxY : b.maxZ;
        return p.nx + p.ny + p.nz > 0 ? Math.abs(lo - p.d) < 1e-4 : Math.abs(hi + p.d) < 1e-4;
    }

    /** What is left of a face when the box in front of it covers a part. */
    private static void outside(List<V> face, AABB b, Plane p, List<List<V>> out) {
        List<V> rest = face;
        for (Plane s : within(b)) {
            if (Math.abs(s.nx * p.nx + s.ny * p.ny + s.nz * p.nz) > 0.5) continue;
            List<V> o = clip(rest, List.of(new Plane(-s.nx, -s.ny, -s.nz, -s.d)), null);
            if (o.size() > 2 && area(o) > 1e-6) out.add(o);
            rest = clip(rest, List.of(s), null);
            if (rest.size() < 3) return;
        }
    }

    private static double area(List<V> v) {
        double x = 0, y = 0, z = 0;
        for (int i = 1; i + 1 < v.size(); i++) {
            V a = v.get(0), b = v.get(i), c = v.get(i + 1);
            double ax = b.x - a.x, ay = b.y - a.y, az = b.z - a.z, bx = c.x - a.x, by = c.y - a.y, bz = c.z - a.z;
            x += ay * bz - az * by; y += az * bx - ax * bz; z += ax * by - ay * bx;
        }
        return Math.sqrt(x * x + y * y + z * z) / 2;
    }

    /** The edge texture is a strip of two pixels in its middle that runs along v. */
    private static void paint(List<BakedQuad> out, BakedQuad edge, AABB arm, Plane p, List<V> face) {
        TextureAtlasSprite s = edge.getSprite();
        boolean alongX = arm.getXsize() > arm.getZsize();
        boolean up = Math.abs(p.ny) < 0.3;
        List<V> v = new ArrayList<>(face.size());
        for (V a : face) {
            double across = alongX ? a.z - arm.minZ : a.x - arm.minX, along = up ? 1 - a.y : alongX ? a.x : a.z;
            v.add(new V(a.x, a.y, a.z, s.getU((float) Math.clamp(7 / 16D + across, 0, 1)), s.getV((float) Math.clamp(along, 0, 1))));
        }
        write(out, new BakedQuad(edge.getVertices(), edge.getTintIndex(), Direction.getNearest(p.nx, p.ny, p.nz), s, edge.isShade()), v);
    }

    private static List<V> read(BakedQuad q, double sx, double sz) {
        int[] d = q.getVertices();
        int n = d.length / 4;
        List<V> v = new ArrayList<>(4);
        for (int i = 0; i < 4; i++) v.add(new V(f(d[i * n]) + sx, f(d[i * n + 1]), f(d[i * n + 2]) + sz, f(d[i * n + 4]), f(d[i * n + 5])));
        return v;
    }

    private static float f(int bits) { return Float.intBitsToFloat(bits); }

    private static void write(List<BakedQuad> out, BakedQuad like, List<V> face) {
        List<V> v = new ArrayList<>(face.size());
        for (V a : face) if (v.isEmpty() || far(a, v.getLast())) v.add(a);
        while (v.size() > 1 && !far(v.getFirst(), v.getLast())) v.removeLast();
        if (v.size() < 3 || area(v) < 1e-7) return;
        double x = 0, y = 0, z = 0;
        V a = v.get(0);
        for (int i = 1; i + 1 < v.size(); i++) {
            V b = v.get(i), c = v.get(i + 1);
            x += (b.y - a.y) * (c.z - a.z) - (b.z - a.z) * (c.y - a.y); y += (b.z - a.z) * (c.x - a.x) - (b.x - a.x) * (c.z - a.z); z += (b.x - a.x) * (c.y - a.y) - (b.y - a.y) * (c.x - a.x);
        }
        double l = Math.sqrt(x * x + y * y + z * z);
        int normal = (int) Math.round(x / l * 127) & 255 | ((int) Math.round(y / l * 127) & 255) << 8 | ((int) Math.round(z / l * 127) & 255) << 16;
        int[] old = like.getVertices();
        int n = old.length / 4;
        for (int i = 1; i + 1 < v.size(); i += 2) {
            V[] c = i + 2 < v.size() ? turned(old, a, v.get(i), v.get(i + 1), v.get(i + 2)) : turned(old, a, v.get(i), v.get(i + 1));
            int[] d = old.clone();
            for (int k = 0; k < 4; k++) {
                d[k * n] = Float.floatToRawIntBits((float) c[k].x); d[k * n + 1] = Float.floatToRawIntBits((float) c[k].y); d[k * n + 2] = Float.floatToRawIntBits((float) c[k].z);
                d[k * n + 4] = Float.floatToRawIntBits((float) c[k].u); d[k * n + 5] = Float.floatToRawIntBits((float) c[k].v);
                d[k * n + 7] = normal;
            }
            out.add(new BakedQuad(d, like.getTintIndex(), like.getDirection(), like.getSprite(), like.isShade(), like.hasAmbientOcclusion()));
        }
    }

    /**
     * Continuity tells how a picture lies on a face from which corner is nearest to the start of the atlas, and from the way around.
     * Cutting moves the first corner, so the corners are turned until both are as in the quad they come from.
     */
    private static V[] turned(int[] old, V... in) {
        int n = old.length / 4;
        float[] u = new float[4], v = new float[4];
        for (int i = 0; i < 4; i++) { u[i] = f(old[i * n + 4]); v[i] = f(old[i * n + 5]); }
        int first = first(u, v);
        double way = way(u, v);
        V[] any = null;
        // a triangle gets its fourth corner on one of its sides
        for (int side = 0; side < (in.length == 4 ? 1 : 3); side++) {
            V[] c = new V[4];
            if (in.length == 4) c = in;
            else for (int i = 0, k = 0; i < 3; i++) { c[k++] = in[i]; if (i == side) c[k++] = in[i].to(in[(i + 1) % 3], 0.5); }
            for (int t = 0; t < 4; t++) {
                V[] w = {c[t], c[(t + 1) % 4], c[(t + 2) % 4], c[(t + 3) % 4]};
                if (any == null) any = w;
                for (int i = 0; i < 4; i++) { u[i] = (float) w[i].u; v[i] = (float) w[i].v; }
                if (first(u, v) == first && way(u, v) * way > 0) return w;
            }
        }
        return any;
    }

    private static int first(float[] u, float[] v) {
        int first = 0;
        float least = 3;
        for (int i = 0; i < 4; i++) { float l = u[i] * u[i] + v[i] * v[i]; if (l < least) { least = l; first = i; } }
        return first;
    }

    private static double way(float[] u, float[] v) { return (u[3] - u[0]) * (v[1] - v[0]) - (v[3] - v[0]) * (u[1] - u[0]); }

    private static boolean far(V a, V b) { return Math.abs(a.x - b.x) + Math.abs(a.y - b.y) + Math.abs(a.z - b.z) > 1e-5; }
}
