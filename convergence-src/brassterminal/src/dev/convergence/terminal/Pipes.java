package dev.convergence.terminal;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.event.level.ChunkEvent;
import net.neoforged.neoforge.items.IItemHandler;

/** What Storage Links, Storage Pipes and terminals have to say about each other. The network ({@link StorageNetwork#scan}) and the looks of the blocks ask the same questions. */
public final class Pipes {
    /** One side of a Storage Link. PORT: the pipe ends in the frame of the box. THROUGH: it runs on over the edge, into another link or against a flat side. */
    public enum LinkSide implements StringRepresentable {
        NONE, PORT, THROUGH;
        @Override public String getSerializedName() { return name().toLowerCase(java.util.Locale.ROOT); }
    }

    /** One side of a Storage Pipe. CLOSED: a wrench shut it, and it stays shut whatever is placed there. */
    public enum PipeSide implements StringRepresentable {
        NONE, OPEN, CLOSED;
        @Override public String getSerializedName() { return name().toLowerCase(java.util.Locale.ROOT); }
    }

    static <T extends Enum<T> & StringRepresentable> EnumProperty<T>[] sides(Class<T> type) {
        @SuppressWarnings("unchecked") EnumProperty<T>[] p = new EnumProperty[6];
        for (Direction d : Direction.values()) p[d.ordinal()] = EnumProperty.create(d.getSerializedName(), type);
        return p;
    }

    static boolean isNetwork(BlockState st) {
        return st.getBlock() instanceof LinkBlock || st.getBlock() instanceof PipeBlock || st.getBlock() instanceof TerminalBlock;
    }

    /** Whether the network leaves this block on that side at all. */
    static boolean open(BlockState st, Direction d) {
        return !(st.getBlock() instanceof PipeBlock) || st.getValue(PipeBlock.SIDES[d.ordinal()]) != PipeSide.CLOSED;
    }

    /** Two network blocks side by side, {@code b} lying in direction {@code d} of {@code a}: does the network pass? Pipes do not grow out of a terminal's screen. */
    static boolean joined(BlockState a, BlockState b, Direction d) {
        return open(a, d) && open(b, d.getOpposite()) && !screen(a, b, d) && !screen(b, a, d.getOpposite());
    }

    private static boolean screen(BlockState terminal, BlockState pipe, Direction d) {
        return terminal.getBlock() instanceof TerminalBlock && pipe.getBlock() instanceof PipeBlock && terminal.getValue(TerminalBlock.FACING) == d;
    }

    /** What the network can use of the block at {@code pos} when it comes from the side {@code from}, or null. */
    static IItemHandler storage(ServerLevel level, BlockPos pos, BlockState st, BlockEntity be, Direction from) {
        if (st.isAir() || st.is(BrassTerminal.EXCLUDED)) return null;
        IItemHandler h = level.getCapability(Capabilities.ItemHandler.BLOCK, pos, st, be, from);
        return h == null || h.getSlots() == 0 ? null : h;
    }

    /** Whether something of the network lies in this direction. Only a server knows what is a storage: elsewhere the answer {@code now} stays. */
    static boolean connects(BlockGetter level, BlockPos pos, BlockState self, Direction d, BlockState other, boolean now) {
        if (isNetwork(other)) return joined(self, other, d);
        if (other.isAir() || other.is(BrassTerminal.EXCLUDED)) return false;
        if (!(level instanceof ServerLevel s)) return now;
        BlockPos n = pos.relative(d);
        BlockEntity be = s.getBlockEntity(n);
        if (storage(s, n, other, be, d.getOpposite()) != null) return true;
        // some storages are only ready a moment after they were placed. The second look does not ask for a third
        if (be != null && !looking && !s.getBlockTicks().hasScheduledTick(pos, self.getBlock())) s.scheduleTick(pos, self.getBlock(), 3);
        return false;
    }

    private static boolean looking;

    /** Looks at all sides again and shows what changed, without a stir among the neighbours. */
    static void look(ServerLevel level, BlockPos pos, BlockState st) {
        looking = true;
        try {
            BlockState now = st;
            for (Direction d : Direction.values()) now = side(level, pos, now, d);
            if (now != st) level.setBlock(pos, now, Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
        } finally { looking = false; }
    }

    private static BlockState side(ServerLevel level, BlockPos pos, BlockState st, Direction d) {
        BlockPos n = pos.relative(d);
        if (!level.isLoaded(n)) return st;
        return st.getBlock() instanceof PipeBlock ? PipeBlock.side(level, pos, st, d, level.getBlockState(n)) : LinkBlock.side(level, pos, st, d, level.getBlockState(n));
    }

    /** A neighbour changed without being replaced, a multiblock that formed for example. */
    static void neighbour(ServerLevel level, BlockPos pos, BlockState st, BlockPos from) {
        Direction d = Direction.fromDelta(from.getX() - pos.getX(), from.getY() - pos.getY(), from.getZ() - pos.getZ());
        if (d == null) return;
        BlockState now = side(level, pos, st, d);
        if (now != st) level.setBlock(pos, now, Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
    }

    static <T extends Enum<T> & StringRepresentable> BlockState turned(BlockState st, EnumProperty<T>[] sides, java.util.function.UnaryOperator<Direction> to) {
        BlockState r = st;
        for (Direction d : Direction.values()) r = r.setValue(sides[to.apply(d).ordinal()], st.getValue(sides[d.ordinal()]));
        return r;
    }

    static java.util.function.UnaryOperator<Direction> by(Rotation r) { return r::rotate; }
    static java.util.function.UnaryOperator<Direction> by(Mirror m) { return m::mirror; }

    /** Links of worlds from before the links showed their connections, and links without any: they get a look at their neighbours as soon as their chunk runs. */
    static void loaded(ChunkEvent.Load e) {
        if (!(e.getLevel() instanceof ServerLevel level) || !(e.getChunk() instanceof net.minecraft.world.level.chunk.LevelChunk chunk)) return;
        Block link = BrassTerminal.LINK.get();
        BlockState old = link.defaultBlockState();
        for (int i = 0; i < chunk.getSectionsCount(); i++) {
            var s = chunk.getSection(i);
            if (s.hasOnlyAir() || !s.maybeHas(st -> st == old)) continue;
            BlockPos at = new BlockPos(chunk.getPos().getMinBlockX(), net.minecraft.core.SectionPos.sectionToBlockCoord(chunk.getSectionYFromSectionIndex(i)), chunk.getPos().getMinBlockZ());
            for (int y = 0; y < 16; y++) for (int z = 0; z < 16; z++) for (int x = 0; x < 16; x++)
                if (s.getBlockState(x, y, z) == old) level.scheduleTick(at.offset(x, y, z), link, 1);
        }
    }

    private Pipes() {}
}
