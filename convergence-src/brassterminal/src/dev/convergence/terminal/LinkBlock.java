package dev.convergence.terminal;

import dev.convergence.terminal.Pipes.LinkSide;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;

/** A storage box with a pipe through it. What touches it is linked; the state only says where the pipe is drawn. */
public class LinkBlock extends Block {
    static final EnumProperty<LinkSide>[] SIDES = Pipes.sides(LinkSide.class);

    public LinkBlock(Properties p) {
        super(p);
        BlockState st = stateDefinition.any();
        for (var s : SIDES) st = st.setValue(s, LinkSide.NONE);
        registerDefaultState(st);
    }

    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) { b.add(SIDES); }

    static BlockState side(BlockGetter level, BlockPos pos, BlockState st, Direction d, BlockState other) {
        EnumProperty<LinkSide> p = SIDES[d.ordinal()];
        if (!Pipes.connects(level, pos, st, d, other, st.getValue(p) != LinkSide.NONE)) return st.setValue(p, LinkSide.NONE);
        boolean flat = other.getBlock() instanceof LinkBlock || !(other.getBlock() instanceof PipeBlock) && other.isFaceSturdy(level, pos.relative(d), d.getOpposite());
        return st.setValue(p, flat ? LinkSide.THROUGH : LinkSide.PORT);
    }

    @Override public BlockState getStateForPlacement(BlockPlaceContext ctx) {
        BlockState st = defaultBlockState();
        for (Direction d : Direction.values()) st = side(ctx.getLevel(), ctx.getClickedPos(), st, d, ctx.getLevel().getBlockState(ctx.getClickedPos().relative(d)));
        return st;
    }

    @Override protected BlockState updateShape(BlockState st, Direction d, BlockState other, LevelAccessor level, BlockPos pos, BlockPos from) { return side(level, pos, st, d, other); }
    @Override protected void neighborChanged(BlockState st, Level level, BlockPos pos, Block block, BlockPos from, boolean moved) { if (level instanceof ServerLevel s) Pipes.neighbour(s, pos, st, from); }
    @Override protected void tick(BlockState st, ServerLevel level, BlockPos pos, RandomSource random) { Pipes.look(level, pos, st); }
    @Override protected BlockState rotate(BlockState st, Rotation r) { return Pipes.turned(st, SIDES, Pipes.by(r)); }
    @Override protected BlockState mirror(BlockState st, Mirror m) { return Pipes.turned(st, SIDES, Pipes.by(m)); }

    // the sides of the box lie a little behind its frame: light has to reach them
    @Override protected float getShadeBrightness(BlockState st, BlockGetter level, BlockPos pos) { return 1; }
    @Override protected boolean skipRendering(BlockState st, BlockState other, Direction d) { return other.is(this) || super.skipRendering(st, other, d); }
}
