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
    /** @param pane the pane with its arms, data what its own model gets, over and under: whether the pane goes on there */
    public record Look(BlockState pane, int mask, ModelData data, boolean over, boolean under) {}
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
        return new Look(s, mask, model(s).getModelData(level, pos, s, ModelData.EMPTY),
                full.max(Direction.Axis.Y) > 0.999 && goesOn(level, pos.above(), pane, false), full.min(Direction.Axis.Y) < 0.001 && goesOn(level, pos.below(), pane, true));
    }

    private static boolean goesOn(BlockAndTintGetter level, BlockPos n, Block pane, boolean top) {
        if (level.getBlockState(n).is(pane)) return true;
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
        BakedModel model = ClientLinks.WEATHER ? Films.bare(model(look.pane)) : model(look.pane);
        if (layer != null && !model.getRenderTypes(look.pane, rand, look.data).contains(layer)) return List.of();
        double sx = Thin.shift(shape, Direction.Axis.X), sz = Thin.shift(shape, Direction.Axis.Z);
        List<BakedQuad> out = new ArrayList<>();
        List<AABB> boxes = planes.isEmpty() ? Thin.full(shape).toAabbs() : List.of();
        BakedQuad edge = null;
        for (int i = -1; i < 6; i++) for (BakedQuad q : model.getQuads(look.pane, i < 0 ? null : Direction.from3DDataValue(i), rand, look.data, layer)) {
            Direction d = q.getDirection();
            if (d == Direction.UP) edge = q;
            List<V> v = read(q, 0, 0);
            if (d == Direction.UP && look.over || d == Direction.DOWN && look.under || d.getAxis().isHorizontal() && (look.mask & 1 << d.get2DDataValue()) != 0 && at(v, d)) continue;
            v = read(q, sx, sz);
            if (!boxes.isEmpty()) for (AABB b : boxes) write(out, q, clip(v, within(b), null));
            else write(out, q, clip(v, planes, null));
        }
        if (edge == null) edge = model.getQuads(look.pane, null, rand, look.data, layer).stream().findFirst().orElse(null);
        if (edge == null) return out;
        // the new faces where the shape cut the pane
        for (AABB arm : Thin.uncut(shape, look.mask).toAabbs()) {
            if (boxes.isEmpty()) { for (Plane p : planes) if (!p.edge()) cap(out, edge, arm, p, planes, null, null); }
            else for (AABB b : boxes) for (Plane p : within(b)) if (!p.edge()) cap(out, edge, arm, p, within(b), boxes, b);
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

    private static void cap(List<BakedQuad> out, BakedQuad edge, AABB arm, Plane p, List<Plane> planes, List<AABB> boxes, AABB mine) {
        // two directions along the plane, u x v = n
        double ux, uy, uz;
        if (Math.abs(p.ny) > 0.9) { ux = 1; uy = -p.nx / p.ny; uz = 0; } else { double l = Math.hypot(p.nx, p.nz); ux = p.nz / l; uy = 0; uz = -p.nx / l; }
        double l = Math.sqrt(ux * ux + uy * uy + uz * uz); ux /= l; uy /= l; uz /= l;
        double vx = p.ny * uz - p.nz * uy, vy = p.nz * ux - p.nx * uz, vz = p.nx * uy - p.ny * ux;
        double cx = p.nx * p.d, cy = p.ny * p.d, cz = p.nz * p.d;
        List<V> v = new ArrayList<>(4);
        for (int[] k : new int[][] {{-4, -4}, {4, -4}, {4, 4}, {-4, 4}}) v.add(new V(cx + ux * k[0] + vx * k[1], cy + uy * k[0] + vy * k[1], cz + uz * k[0] + vz * k[1], 0, 0));
        v = clip(clip(v, planes, p), within(arm), null);
        if (v.size() < 3) return;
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
            V[] c = {a, v.get(i), v.get(i + 1), v.get(Math.min(i + 2, v.size() - 1))};
            int[] d = old.clone();
            for (int k = 0; k < 4; k++) {
                d[k * n] = Float.floatToRawIntBits((float) c[k].x); d[k * n + 1] = Float.floatToRawIntBits((float) c[k].y); d[k * n + 2] = Float.floatToRawIntBits((float) c[k].z);
                d[k * n + 4] = Float.floatToRawIntBits((float) c[k].u); d[k * n + 5] = Float.floatToRawIntBits((float) c[k].v);
                d[k * n + 7] = normal;
            }
            out.add(new BakedQuad(d, like.getTintIndex(), like.getDirection(), like.getSprite(), like.isShade(), like.hasAmbientOcclusion()));
        }
    }

    private static boolean far(V a, V b) { return Math.abs(a.x - b.x) + Math.abs(a.y - b.y) + Math.abs(a.z - b.z) > 1e-5; }
}
