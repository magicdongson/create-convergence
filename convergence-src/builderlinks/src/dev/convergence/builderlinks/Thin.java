package dev.convergence.builderlinks;

import com.kruf.createcopycatcasing.copycat.ICopycatEncasedBlock;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.TickTask;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.IronBarsBlock;
import net.minecraft.world.level.block.PipeBlock;
import net.minecraft.world.level.block.WallBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.shapes.BooleanOp;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.client.model.data.ModelProperty;
import xfacthd.framedblocks.api.block.blockentity.FramedBlockEntity;
import xfacthd.framedblocks.api.block.blockentity.IFramedDoubleBlockEntity;
import xfacthd.framedblocks.api.camo.CamoContainer;
import xfacthd.framedblocks.common.block.IFramedDoubleBlock;

/**
 * A framed part with a glass pane on it is as thin as the pane: the pane that would stand in this block, cut to the shape of the part.
 * It reaches for the blocks around it as a pane does, and panes reach for it.
 */
public final class Thin {
    /** The pane a part was given, in the model data of that part. */
    public static final ModelProperty<Block> PANE = new ModelProperty<>();

    /** One shape of a framed block. @param pane the pane on it, or null */
    public record Part(BlockState shape, Block pane) {
        /** A shape that is no thicker than a pane anyway keeps it as it is. */
        public boolean thin() { return pane != null && chunky(shape); }
    }

    /** Whether Offgrid can put panes into slabs. */
    static final boolean SLOTS = net.neoforged.fml.loading.LoadingModList.get().getModFileById("offgrid") != null;
    private static final double EPS = 1 / 64D;
    private static final Map<BlockState, VoxelShape> FULL = new ConcurrentHashMap<>();
    private record Side(BlockState shape, Direction side) {}
    private static final Map<Side, Boolean> REACH = new ConcurrentHashMap<>();
    private record Cut(BlockState shape, int mask) {}
    private static final Map<Cut, VoxelShape> CUT = new ConcurrentHashMap<>();
    private record Meet(BlockState mine, BlockState theirs, Direction side) {}
    private static final Map<Meet, Boolean> MEET = new ConcurrentHashMap<>();

    private record End(BlockState stairs, Direction side, double lo) {}
    private static final Map<End, Boolean> TIP = new ConcurrentHashMap<>();

    public static Block paneOf(CamoContainer<?, ?> camo) {
        if (camo.isEmpty() || !(camo.getFactory() instanceof PaneCamo)) return null;
        Block b = BuiltInRegistries.BLOCK.get(BuiltInRegistries.BLOCK.getKey(camo.getContent().getAsBlockState().getBlock()).withSuffix("_pane"));
        return b instanceof IronBarsBlock ? b : null;
    }

    public static boolean chunky(BlockState shape) {
        if (!shape.is(Frames.SHAPES) || shape.getBlock() instanceof IronBarsBlock || shape.getBlock() instanceof WallBlock) return false;
        VoxelShape s = full(shape);
        if (s.isEmpty()) return false;
        var b = s.bounds();
        return b.getXsize() > 0.49 && b.getYsize() > 0.24 && b.getZsize() > 0.49;
    }

    /** The framed block here, or the one that a casing here looks like. */
    public static FramedBlockEntity at(BlockGetter level, BlockPos pos) {
        if (level.getBlockEntity(pos) instanceof FramedBlockEntity f) return f;
        return level.getBlockState(pos).getBlock() instanceof ICopycatEncasedBlock ? Frames.frame(level, pos) : null;
    }

    /** @return the shapes this framed block is made of, or null when there is no pane on any of them */
    public static List<Part> parts(FramedBlockEntity be) {
        if (be == null) return null;
        Block one = paneOf(be.getCamo());
        if (!(be instanceof IFramedDoubleBlockEntity two) || !(be.getBlockState().getBlock() instanceof IFramedDoubleBlock block))
            return one == null ? null : List.of(new Part(be.getBlockState(), one));
        Block other = paneOf(two.getCamoTwo());
        if (one == null && other == null) return null;
        var pair = block.getCache(be.getBlockState()).getBlockPair();
        return List.of(new Part(pair.getA(), one), new Part(pair.getB(), other));
    }

    public static boolean anyThin(List<Part> parts) {
        if (parts != null) for (Part p : parts) if (p.thin()) return true;
        return false;
    }

    public static VoxelShape full(BlockState shape) { return FULL.computeIfAbsent(shape, s -> s.getShape(EmptyBlockGetter.INSTANCE, BlockPos.ZERO)); }

    /** A pane stands in the middle of the block, unless the part ends there: then it moves until it is inside. */
    public static double shift(BlockState shape, Direction.Axis axis) {
        VoxelShape s = full(shape);
        double lo = s.min(axis), hi = s.max(axis);
        return lo > 7 / 16D ? lo - 7 / 16D : hi < 9 / 16D ? hi - 9 / 16D : 0;
    }

    /** The end of an arm, a sliver at the face it goes to. */
    private static VoxelShape end(BlockState shape, Direction d) {
        double x = shift(shape, Direction.Axis.X), z = shift(shape, Direction.Axis.Z), a = 7 / 16D, b = 9 / 16D;
        return switch (d) {
            case NORTH -> Shapes.box(a + x, 0, 0, b + x, 1, EPS);
            case SOUTH -> Shapes.box(a + x, 0, 1 - EPS, b + x, 1, 1);
            case WEST -> Shapes.box(0, 0, a + z, EPS, 1, b + z);
            default -> Shapes.box(1 - EPS, 0, a + z, 1, 1, b + z);
        };
    }

    /** Whether a pane in this part would come out at that side. */
    public static boolean reaches(BlockState shape, Direction d) {
        return d.getAxis().isHorizontal() && REACH.computeIfAbsent(new Side(shape, d), k -> {
            VoxelShape s = Shapes.join(full(k.shape), end(k.shape, k.side), BooleanOp.AND);
            return !s.isEmpty() && s.max(Direction.Axis.Y) - s.min(Direction.Axis.Y) > 0.1;
        });
    }

    /** Whether the other shape, in the block next door, covers the end of the arm. */
    private static boolean covers(BlockState mine, BlockState theirs, Direction d) {
        return MEET.computeIfAbsent(new Meet(mine, theirs, d), k -> {
            Direction s = k.side;
            VoxelShape arm = Shapes.join(full(k.mine), end(k.mine, s), BooleanOp.AND);
            if (arm.isEmpty()) return false;
            // the same strip, as the block next door sees it
            VoxelShape there = arm.move(-s.getStepX() * (1 - EPS), 0, -s.getStepZ() * (1 - EPS));
            return !Shapes.joinIsNotEmpty(there.optimize(), full(k.theirs), BooleanOp.ONLY_FIRST);
        });
    }

    /** What comes out of a framed block toward a pane on that side. */
    public static boolean meetsPane(BlockGetter level, BlockPos pos, Direction side) {
        List<Part> parts = parts(at(level, pos));
        if (parts != null) for (Part p : parts) if (p.thin() && reaches(p.shape, side)) return true;
        return false;
    }

    /** Whether a pane whose end lies from lo to lo + 2/16 along that side holds on to the narrow end of vertical stairs. They are half a block wide there and cover half of the pane. */
    private static boolean tip(BlockState stairs, Direction side, double lo) {
        if (!BuiltInRegistries.BLOCK.getKey(stairs.getBlock()).getPath().contains("vertical")) return false;
        return TIP.computeIfAbsent(new End(stairs, side, lo), k -> {
            double hi = k.lo + 2 / 16D;
            VoxelShape on = Shapes.join(full(k.stairs), switch (k.side) {
                case NORTH -> Shapes.box(k.lo, 0, 0, hi, 1, EPS);
                case SOUTH -> Shapes.box(k.lo, 0, 1 - EPS, hi, 1, 1);
                case WEST -> Shapes.box(0, 0, k.lo, EPS, 1, hi);
                default -> Shapes.box(1 - EPS, 0, k.lo, 1, 1, hi);
            }, BooleanOp.AND);
            if (on.isEmpty()) return false;
            var b = on.bounds();
            return b.getYsize() > 0.999 && Math.max(k.side.getAxis() == Direction.Axis.X ? b.getZsize() : 0, k.side.getAxis() == Direction.Axis.Z ? b.getXsize() : 0) > 0.06
                    && !Shapes.joinIsNotEmpty(Shapes.create(b), on, BooleanOp.ONLY_FIRST);
        });
    }

    /** What a plain pane holds on to besides what the game lets it. */
    public static boolean takesPane(BlockGetter level, BlockPos pos, Direction side) {
        if (meetsPane(level, pos, side)) return true;
        FramedBlockEntity be = at(level, pos);
        List<Part> parts = parts(be);
        if (parts == null) return tip(be != null ? be.getBlockState() : level.getBlockState(pos), side, 7 / 16D);
        for (Part p : parts) if (!p.thin() && tip(p.shape, side, 7 / 16D)) return true;
        return false;
    }

    private static boolean isCut(BlockGetter level, BlockPos pos, Direction d) {
        Level l = level instanceof Level w ? w : net.neoforged.fml.loading.FMLEnvironment.dist.isClient() ? ClientLinks.level() : null;
        return l != null && (Panes.isCut(l, pos, d) || Panes.isCut(l, pos.relative(d), d.getOpposite()));
    }

    /** @param parts all of the block, @param p the thin one that is asked about. @return a bit for each side that its pane goes to */
    public static int mask(BlockGetter level, BlockPos pos, List<Part> parts, Part p) {
        int m = 0;
        for (Direction d : Direction.Plane.HORIZONTAL) if (attaches(level, pos, parts, p, d)) m |= 1 << d.get2DDataValue();
        return m;
    }

    private static boolean attaches(BlockGetter level, BlockPos pos, List<Part> parts, Part p, Direction d) {
        if (!reaches(p.shape, d)) { // it ends inside the block: at the other half, when that is what stands there
            for (Part o : parts) if (o != p && !o.thin() && reaches(o.shape, d)) return true;
            return false;
        }
        if (isCut(level, pos, d)) return false;
        BlockPos n = pos.relative(d);
        if (level instanceof Level l && !l.isLoaded(n)) return false;
        BlockState s = level.getBlockState(n);
        if (SLOTS && SlabPanes.at(level, n) instanceof SlabPanes.Slot slot && SlabPanes.reaches(slot, d.getOpposite())) return true;
        FramedBlockEntity be = at(level, n);
        double lo = 7 / 16D + shift(p.shape, d.getClockWise().getAxis());
        if (be == null) return ((IronBarsBlock) p.pane).attachsTo(s, !s.is(BlockTags.LEAVES) && s.isFaceSturdy(level, n, d.getOpposite())) || tip(s, d.getOpposite(), lo);
        if (s.getBlock() instanceof IronBarsBlock) return true;
        List<Part> theirs = parts(be);
        if (theirs == null) return covers(p.shape, be.getBlockState(), d) || tip(be.getBlockState(), d.getOpposite(), lo);
        for (Part o : theirs) if (o.thin() ? reaches(o.shape, d.getOpposite()) : covers(p.shape, o.shape, d) || tip(o.shape, d.getOpposite(), lo)) return true;
        return false;
    }

    /** What a shape leaves of its pane. @param tight whether the boxes already lie within the pane, so that most of their sides are no cuts */
    public record Room(List<AABB> boxes, boolean tight) {}
    private static final Map<Cut, Room> ROOM = new ConcurrentHashMap<>();

    /**
     * Shapes with a corner, as stairs, end in the middle of the block, and that is in the middle of a pane along that side: half of the pane
     * was cut off lengthwise, and what was left showed the cut. There the shape goes on to the other face of the pane.
     */
    public static Room room(BlockState shape, int mask) {
        return ROOM.computeIfAbsent(new Cut(shape, mask), k -> {
            List<AABB> base = full(k.shape).toAabbs();
            if (shift(k.shape, Direction.Axis.X) != 0 || shift(k.shape, Direction.Axis.Z) != 0) return new Room(base, false);
            int ns = 1 << Direction.NORTH.get2DDataValue() | 1 << Direction.SOUTH.get2DDataValue(), ew = 15 & ~ns;
            boolean half = false;
            for (Direction d : Direction.Plane.HORIZONTAL) if ((k.mask & 1 << d.get2DDataValue()) != 0)
                for (AABB b : Shapes.join(full(k.shape), end(k.shape, d), BooleanOp.AND).toAabbs()) half |= (d.getAxis() == Direction.Axis.X ? b.getZsize() : b.getXsize()) < 0.12;
            if (!half) return new Room(base, false);
            VoxelShape wideX = Shapes.empty(), wideZ = Shapes.empty();
            for (AABB b : base) {
                wideX = Shapes.or(wideX, Shapes.create(new AABB(past(b.minX, 7 / 16D), b.minY, b.minZ, past(b.maxX, 9 / 16D), b.maxY, b.maxZ)));
                wideZ = Shapes.or(wideZ, Shapes.create(new AABB(b.minX, b.minY, past(b.minZ, 7 / 16D), b.maxX, b.maxY, past(b.maxZ, 9 / 16D))));
            }
            VoxelShape out = Shapes.empty();
            if ((k.mask & ns) != 0) out = Shapes.or(out, Shapes.join(arms(k.shape, k.mask & ns), wideX, BooleanOp.AND));
            if ((k.mask & ew) != 0) out = Shapes.or(out, Shapes.join(arms(k.shape, k.mask & ew), wideZ, BooleanOp.AND));
            return new Room(out.optimize().toAabbs(), true);
        });
    }

    private static double past(double at, double to) { return Math.abs(at - 0.5) < 1e-6 ? to : at; }

    /** The arms of a pane that stands in the middle. */
    static VoxelShape arms(int mask) { return arms(null, mask).optimize(); }

    private static VoxelShape arms(BlockState shape, int mask) {
        double a = 7 / 16D, b = 9 / 16D;
        VoxelShape s = Shapes.box(a, 0, a, b, 1, b);
        if ((mask & 1 << Direction.NORTH.get2DDataValue()) != 0) s = Shapes.or(s, Shapes.box(a, 0, 0, b, 1, a));
        if ((mask & 1 << Direction.SOUTH.get2DDataValue()) != 0) s = Shapes.or(s, Shapes.box(a, 0, b, b, 1, 1));
        if ((mask & 1 << Direction.WEST.get2DDataValue()) != 0) s = Shapes.or(s, Shapes.box(0, 0, a, a, 1, b));
        if ((mask & 1 << Direction.EAST.get2DDataValue()) != 0) s = Shapes.or(s, Shapes.box(b, 0, a, 1, 1, b));
        return shape == null ? s : s.move(shift(shape, Direction.Axis.X), 0, shift(shape, Direction.Axis.Z));
    }

    /** The pane in this part, not cut to it yet. */
    public static VoxelShape uncut(BlockState shape, int mask) { return arms(shape, mask).optimize(); }

    /** @return what can be touched of a framed block with a pane on it, or null when there is none */
    public static VoxelShape shape(BlockGetter level, BlockPos pos, FramedBlockEntity be) {
        List<Part> parts = parts(be);
        if (!anyThin(parts)) return null;
        VoxelShape all = Shapes.empty();
        for (Part p : parts) {
            VoxelShape s = !p.thin() ? full(p.shape) : CUT.computeIfAbsent(new Cut(p.shape, mask(level, pos, parts, p)), k -> {
                Room r = room(k.shape, k.mask);
                if (!r.tight) return Shapes.join(uncut(k.shape, k.mask), full(k.shape), BooleanOp.AND).optimize();
                VoxelShape v = Shapes.empty();
                for (AABB b : r.boxes) v = Shapes.or(v, Shapes.create(b));
                return v.optimize();
            });
            all = all.isEmpty() ? s : Shapes.or(all, s);
        }
        return all;
    }

    public static BlockState state(Block pane, int mask) {
        BlockState s = pane.defaultBlockState();
        for (Direction d : Direction.Plane.HORIZONTAL) s = s.setValue(PipeBlock.PROPERTY_BY_DIRECTION.get(d), (mask & 1 << d.get2DDataValue()) != 0);
        return s;
    }

    /** What connected textures see. @return null to let the framed block answer */
    public static BlockState appearance(FramedBlockEntity be, BlockPos pos, BlockPos from) {
        List<Part> parts = parts(be);
        if (parts == null) return null;
        int x = from.getX() - pos.getX(), y = from.getY() - pos.getY(), z = from.getZ() - pos.getZ();
        for (Part p : parts) {
            if (p.pane == null || !p.thin() && !(p.shape.getBlock() instanceof IronBarsBlock)) continue;
            VoxelShape s = full(p.shape);
            if (y > 0 && s.max(Direction.Axis.Y) < 1 || y < 0 && s.min(Direction.Axis.Y) > 0) continue;
            Direction d = x == 0 && z == 0 ? null : x != 0 && z != 0 ? null : Direction.getNearest(x, 0, z);
            if (d == null || !p.thin() || reaches(p.shape, d)) return p.pane.defaultBlockState();
        }
        return null;
    }

    /** Lets the panes around look again. They are asked only when a block changes, and a camo is no change of block. */
    public static void poke(Level level, BlockPos pos) {
        if (!(level instanceof ServerLevel)) return;
        BlockState here = level.getBlockState(pos);
        for (Direction d : Direction.Plane.HORIZONTAL) {
            BlockPos n = pos.relative(d);
            if (!level.isLoaded(n)) continue;
            BlockState s = level.getBlockState(n);
            if (!(s.getBlock() instanceof IronBarsBlock)) continue;
            BlockState now = s.updateShape(d.getOpposite(), here, level, n, pos);
            if (now != s) level.setBlock(n, now, Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
        }
    }

    public static void pokeSoon(Level level, BlockPos pos) {
        if (level instanceof ServerLevel s) s.getServer().tell(new TickTask(s.getServer().getTickCount() + 1, () -> { if (s.isLoaded(pos)) poke(s, pos); }));
    }

    /** The side of a thin part that was clicked, for the wrench. */
    static boolean joined(Level level, BlockPos pos, Direction d) {
        List<Part> parts = parts(at(level, pos));
        if (parts != null) for (Part p : parts) if (p.thin() && reaches(p.shape, d) && attaches(level, pos, parts, p, d)) return true;
        return false;
    }
}
