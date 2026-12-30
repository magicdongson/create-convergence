package dev.convergence.builderlinks;

import dev.tazer.offgrid.world.Blocklogging;
import dev.tazer.offgrid.world.Cell;
import dev.tazer.offgrid.world.OffgridLevel;
import dev.tazer.offgrid.world.Overlay;
import dev.tazer.offgrid.world.Overlays;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.IronBarsBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/** A pane that Offgrid keeps in the same block as a slab or stairs. Only loaded when Offgrid is there. */
public final class SlabPanes {
    /** @param state the pane with its arms, boxes the part of the block that the slab leaves to it */
    public record Slot(BlockState state, List<AABB> boxes) {}

    private static final Map<List<AABB>, List<AABB>> APART = new ConcurrentHashMap<>();

    public static Slot at(BlockGetter level, BlockPos pos) {
        OffgridLevel og = OffgridLevel.find(level);
        if (og == null || og.isEmpty()) return null;
        Cell cell = og.getCell(pos);
        if (cell == null || !cell.hasOverlays()) return null;
        for (Overlay o : cell.overlays()) {
            Slot s = slot(level, pos, o);
            if (s != null) return s;
        }
        return null;
    }

    private static Slot slot(BlockGetter level, BlockPos pos, Overlay o) {
        BlockState s = o.getState();
        if (!(s.getBlock() instanceof IronBarsBlock) || !Overlays.isZero(o.getOffset())) return null;
        BlockState host = Blocklogging.hostState(level, pos);
        if (host == null || host.getRenderShape() != RenderShape.MODEL) return null;
        var log = Blocklogging.at(level, pos, o);
        if (log == null || log.open() == null || log.open().isEmpty()) return null;
        // Offgrid's boxes lie across each other
        return new Slot(s, APART.computeIfAbsent(List.copyOf(log.open()), k -> {
            VoxelShape all = Shapes.empty();
            for (AABB b : k) all = Shapes.or(all, Shapes.create(b.intersect(new AABB(0, 0, 0, 1, 1, 1))));
            return all.optimize().toAabbs();
        }));
    }

    /** Whether the chunk draws this one itself, joined and with weather. Offgrid leaves it out then. */
    public static boolean drawn(BlockGetter level, BlockPos pos, Overlay o) {
        Slot s = ClientLinks.DRAWS_SLOTS ? slot(level, pos, o) : null;
        return s != null && s.equals(at(level, pos));
    }

    public static boolean reaches(Slot s, Direction side) {
        for (AABB b : s.boxes) if (switch (side) {
            case UP -> b.maxY > 0.999; case DOWN -> b.minY < 0.001; case SOUTH -> b.maxZ > 0.999; case NORTH -> b.minZ < 0.001; case EAST -> b.maxX > 0.999; case WEST -> b.minX < 0.001;
        }) return true;
        return false;
    }

    /** What joined glass at another place sees here: the pane, when that comes out toward it. */
    public static BlockState seen(BlockGetter level, BlockPos pos, BlockPos from) {
        Slot s = at(level, pos);
        if (s == null) return null;
        int x = from.getX() - pos.getX(), y = from.getY() - pos.getY(), z = from.getZ() - pos.getZ();
        if (y > 0 && !reaches(s, Direction.UP) || y < 0 && !reaches(s, Direction.DOWN)) return null;
        if (x != 0 && z == 0 && !reaches(s, x > 0 ? Direction.EAST : Direction.WEST) || z != 0 && x == 0 && !reaches(s, z > 0 ? Direction.SOUTH : Direction.NORTH)) return null;
        return s.state.getBlock().defaultBlockState();
    }

    private SlabPanes() {}
}
