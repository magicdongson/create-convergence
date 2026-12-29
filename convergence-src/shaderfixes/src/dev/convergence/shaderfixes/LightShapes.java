package dev.convergence.shaderfixes;

import it.unimi.dsi.fastutil.objects.Object2IntMap;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import java.util.IdentityHashMap;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.slf4j.LoggerFactory;

/** Eclipse spreads coloured light from block to block and takes every block that is not in its list for a solid cube. A shelf, a chopping
 *  board or any other small thing of a mod then left a black cloud on the wall behind it. Here such blocks get the numbers the pack has
 *  for things that light passes, by their shape. Blocks in the pack's list, solid blocks and lamps keep what they have. */
public final class LightShapes {
    /** The pack's numbers: all light passes, then three quarters, half and one quarter of it. */
    private static final int ALL = 50, MOST = 51, HALF = 52, LITTLE = 53;
    private static final int SLAB_TOP = 407, SLAB_BOTTOM = 408, PANEL_DOWN = 410, PANEL_UP = 411, PANEL_SOUTH = 412, PANEL_WEST = 413, PANEL_NORTH = 414, PANEL_EAST = 415;
    private static final Map<BlockState, Integer> SHAPES = new IdentityHashMap<>();

    private LightShapes() {}

    public static void add(Object2IntMap<BlockState> ids) {
        // another shader pack has other numbers
        if (ids == null || id(ids, Blocks.LEVER) != ALL || id(ids, Blocks.OAK_FENCE_GATE) != MOST || id(ids, Blocks.IRON_BARS) != HALF || id(ids, Blocks.BELL) != LITTLE
            || ids.getOrDefault(Blocks.OAK_SLAB.defaultBlockState(), -1) != SLAB_BOTTOM) return;
        long start = System.nanoTime();
        int n = 0;
        var known = new Object2IntOpenHashMap<Block>();
        for (BlockState s : Block.BLOCK_STATE_REGISTRY) {
            if (s.isAir() || ids.containsKey(s)) continue;
            int id = SHAPES.computeIfAbsent(s, LightShapes::of);
            if (id > 0) { ids.put(s, id); known.addTo(s.getBlock(), 1); n++; }
        }
        LoggerFactory.getLogger("shaderfixes").info("Coloured light passes {} more blocks ({} states), found in {} ms", known.size(), n, (System.nanoTime() - start) / 1000000);
    }

    private static int id(Object2IntMap<BlockState> ids, Block b) { return ids.getOrDefault(b.defaultBlockState(), -1); }

    /** 0: leave it alone. */
    private static int of(BlockState s) {
        try {
            if (s.getLightEmission() > 0 || !s.getFluidState().isEmpty() && !s.hasProperty(BlockStateProperties.WATERLOGGED)) return 0;
            VoxelShape shape = s.getShape(EmptyBlockGetter.INSTANCE, BlockPos.ZERO);
            if (shape.isEmpty()) return s.canOcclude() ? 0 : ALL;
            Direction closed = null;
            int sides = 0;
            for (Direction d : Direction.values()) if (Block.isFaceFull(shape, d)) { closed = d; sides++; }
            if (sides == 6) return s.canOcclude() ? 0 : MOST; // glass and models smaller than their outline
            if (sides > 1) return 0;
            double full = 0;
            for (AABB b : shape.toAabbs()) full += b.getXsize() * b.getYsize() * b.getZsize();
            if (closed == null) return full < .3 ? ALL : full < .55 ? MOST : full < .8 ? HALF : LITTLE;
            return switch (closed) {
                case DOWN -> full < .4 ? PANEL_DOWN : SLAB_BOTTOM;
                case UP -> full < .4 ? PANEL_UP : SLAB_TOP;
                case SOUTH -> PANEL_SOUTH;
                case WEST -> PANEL_WEST;
                case NORTH -> PANEL_NORTH;
                case EAST -> PANEL_EAST;
            };
        } catch (RuntimeException e) { return 0; } // a shape that needs its place in a world
    }
}
