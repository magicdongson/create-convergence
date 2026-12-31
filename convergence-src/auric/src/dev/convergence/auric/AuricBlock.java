package dev.convergence.auric;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public final class AuricBlock extends BaseEntityBlock {
    public static final EnumProperty<Primal> PRIMAL = EnumProperty.create("primal", Primal.class);
    private static final MapCodec<AuricBlock> CODEC = simpleCodec(AuricBlock::new);
    private static final VoxelShape SHAPE = Shapes.or(Block.box(2, 0, 2, 14, 2, 14), Block.box(1.5, 2, 6, 14.5, 15.5, 10));

    public AuricBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(PRIMAL, Primal.AER).setValue(BlockStateProperties.LIT, false));
    }

    @Override protected MapCodec<AuricBlock> codec() { return CODEC; }
    @Override protected RenderShape getRenderShape(BlockState state) { return RenderShape.MODEL; }
    @Override protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) { return SHAPE; }
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) { b.add(PRIMAL, BlockStateProperties.LIT); }
    @Override public BlockEntity newBlockEntity(BlockPos pos, BlockState state) { return new AuricBlockEntity(pos, state); }

    @Override public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return createTickerHelper(type, Auric.TYPE.get(), level.isClientSide ? AuricBlockEntity::clientTick : AuricBlockEntity::serverTick);
    }

    /** An empty hand picks the next aspect, sneaking the one before. */
    @Override protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!player.getMainHandItem().isEmpty()) return InteractionResult.PASS;
        if (!level.isClientSide) {
            Primal p = state.getValue(PRIMAL).next(player.isShiftKeyDown());
            level.setBlock(pos, state.setValue(PRIMAL, p), Block.UPDATE_ALL);
            level.playSound(null, pos, SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.BLOCKS, 1, 0.8F + 0.1F * p.ordinal());
            player.displayClientMessage(Component.translatable(p.flux > 0 ? "auric.tuned.flux" : "auric.tuned", p.title(), p.source, p.vis()), true);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
