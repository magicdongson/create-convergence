package dev.convergence.terminal;

import com.simibubi.create.content.equipment.wrench.IWrenchable;
import dev.convergence.terminal.Pipes.PipeSide;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.SimpleWaterloggedBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Carries a storage network from place to place. It joins links, terminals, other pipes and storages by itself; a wrench shuts single sides, so that two lines can run side by side. */
public class PipeBlock extends Block implements SimpleWaterloggedBlock, IWrenchable {
    static final EnumProperty<PipeSide>[] SIDES = Pipes.sides(PipeSide.class);
    static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;
    /** By which sides are open, one bit each. */
    private static final VoxelShape[] SHAPES = new VoxelShape[64];

    static {
        VoxelShape[] arms = {box(5, 0, 5, 11, 5, 11), box(5, 11, 5, 11, 16, 11), box(5, 5, 0, 11, 11, 5), box(5, 5, 11, 11, 11, 16), box(0, 5, 5, 5, 11, 11), box(11, 5, 5, 16, 11, 11)};
        VoxelShape[] rings = {box(4, 0, 4, 12, 1, 12), box(4, 15, 4, 12, 16, 12), box(4, 4, 0, 12, 12, 1), box(4, 4, 15, 12, 12, 16), box(0, 4, 4, 1, 12, 12), box(15, 4, 4, 16, 12, 12)};
        for (int m = 0; m < 64; m++) {
            VoxelShape s = box(5, 5, 5, 11, 11, 11);
            for (int i = 0; i < 6; i++) if ((m >> i & 1) != 0) s = Shapes.or(s, arms[i], rings[i]);
            SHAPES[m] = s;
        }
    }

    public PipeBlock(Properties p) {
        super(p);
        BlockState st = stateDefinition.any().setValue(WATERLOGGED, false);
        for (var s : SIDES) st = st.setValue(s, PipeSide.NONE);
        registerDefaultState(st);
    }

    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) { b.add(SIDES).add(WATERLOGGED); }

    static BlockState side(BlockGetter level, BlockPos pos, BlockState st, Direction d, BlockState other) {
        EnumProperty<PipeSide> p = SIDES[d.ordinal()];
        PipeSide now = st.getValue(p);
        return now == PipeSide.CLOSED ? st : st.setValue(p, Pipes.connects(level, pos, st, d, other, now == PipeSide.OPEN) ? PipeSide.OPEN : PipeSide.NONE);
    }

    @Override public BlockState getStateForPlacement(BlockPlaceContext ctx) {
        Level level = ctx.getLevel();
        BlockPos pos = ctx.getClickedPos();
        BlockState st = defaultBlockState().setValue(WATERLOGGED, level.getFluidState(pos).getType() == Fluids.WATER);
        for (Direction d : Direction.values()) st = side(level, pos, st, d, level.getBlockState(pos.relative(d)));
        return st;
    }

    @Override protected BlockState updateShape(BlockState st, Direction d, BlockState other, LevelAccessor level, BlockPos pos, BlockPos from) {
        if (st.getValue(WATERLOGGED)) level.scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(level));
        return side(level, pos, st, d, other);
    }

    @Override protected void neighborChanged(BlockState st, Level level, BlockPos pos, Block block, BlockPos from, boolean moved) { if (level instanceof ServerLevel s) Pipes.neighbour(s, pos, st, from); }
    @Override protected void tick(BlockState st, ServerLevel level, BlockPos pos, RandomSource random) { Pipes.look(level, pos, st); }
    @Override protected BlockState rotate(BlockState st, Rotation r) { return Pipes.turned(st, SIDES, Pipes.by(r)); }
    @Override protected BlockState mirror(BlockState st, Mirror m) { return Pipes.turned(st, SIDES, Pipes.by(m)); }
    @Override protected FluidState getFluidState(BlockState st) { return st.getValue(WATERLOGGED) ? Fluids.WATER.getSource(false) : super.getFluidState(st); }
    @Override protected boolean isPathfindable(BlockState st, PathComputationType type) { return false; }

    @Override protected VoxelShape getShape(BlockState st, BlockGetter level, BlockPos pos, CollisionContext ctx) {
        int m = 0;
        for (int i = 0; i < 6; i++) if (st.getValue(SIDES[i]) == PipeSide.OPEN) m |= 1 << i;
        return SHAPES[m];
    }

    /** The wrench shuts the side it is used on, or opens it again; it does not matter from which of the two pipes. */
    @Override public InteractionResult onWrenched(BlockState st, UseOnContext ctx) {
        Level level = ctx.getLevel();
        if (level.isClientSide) return InteractionResult.SUCCESS;
        BlockPos pos = ctx.getClickedPos();
        Direction d = pointed(ctx.getClickLocation().subtract(Vec3.atCenterOf(pos)), ctx.getClickedFace());
        BlockPos n = pos.relative(d);
        BlockState other = level.getBlockState(n);
        PipeSide mine = st.getValue(SIDES[d.ordinal()]);
        Direction back = d.getOpposite();
        if (mine != PipeSide.CLOSED && other.getBlock() instanceof PipeBlock && other.getValue(SIDES[back.ordinal()]) == PipeSide.CLOSED)
            level.setBlock(n, side(level, n, other.setValue(SIDES[back.ordinal()], PipeSide.NONE), back, st), Block.UPDATE_ALL); // my side follows by itself
        else level.setBlock(pos, mine != PipeSide.CLOSED ? st.setValue(SIDES[d.ordinal()], PipeSide.CLOSED) : side(level, pos, st.setValue(SIDES[d.ordinal()], PipeSide.NONE), d, other), Block.UPDATE_ALL);
        IWrenchable.playRotateSound(level, pos);
        return InteractionResult.SUCCESS;
    }

    /** Which side someone means who points at this place, seen from the middle of the block: an arm, or else the face. */
    static Direction pointed(Vec3 at, Direction face) {
        double x = Math.abs(at.x), y = Math.abs(at.y), z = Math.abs(at.z), max = Math.max(x, Math.max(y, z));
        if (Math.abs(at.get(face.getAxis())) > max - 1e-4) return face;
        return Direction.getNearest(x == max ? at.x : 0, y == max ? at.y : 0, z == max ? at.z : 0);
    }

    @Override public void appendHoverText(ItemStack stack, Item.TooltipContext ctx, List<Component> tip, TooltipFlag flag) {
        tip.add(Component.translatable("block.brassterminal.storage_pipe.tip").withStyle(ChatFormatting.GRAY));
        tip.add(Component.translatable("block.brassterminal.storage_pipe.tip.wrench").withStyle(ChatFormatting.DARK_GRAY));
    }
}
