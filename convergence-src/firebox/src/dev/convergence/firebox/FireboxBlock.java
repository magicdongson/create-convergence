package dev.convergence.firebox;

import com.mojang.serialization.MapCodec;
import com.simibubi.create.content.processing.basin.BasinBlockEntity;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlock;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlock.HeatLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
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
import net.minecraft.world.phys.BlockHitResult;

/** Uses Create's own heat property, so a Basin reads it like a burner. It only ever reaches "smouldering", which is too cool for heated recipes. */
public final class FireboxBlock extends BaseEntityBlock {
    private static final MapCodec<FireboxBlock> CODEC = simpleCodec(FireboxBlock::new);

    public FireboxBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(BlazeBurnerBlock.HEAT_LEVEL, HeatLevel.NONE).setValue(BlockStateProperties.LIT, false));
    }

    @Override protected MapCodec<FireboxBlock> codec() { return CODEC; }
    @Override protected RenderShape getRenderShape(BlockState state) { return RenderShape.MODEL; }
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) { b.add(BlazeBurnerBlock.HEAT_LEVEL, BlockStateProperties.LIT); }
    @Override public BlockEntity newBlockEntity(BlockPos pos, BlockState state) { return new FireboxBlockEntity(pos, state); }

    static int light(BlockState s) { return hot(s) ? 13 : s.getValue(BlockStateProperties.LIT) ? 7 : 0; }
    public static boolean hot(BlockState s) { return s.getBlock() instanceof FireboxBlock && s.getValue(BlazeBurnerBlock.HEAT_LEVEL) != HeatLevel.NONE; }

    @Override public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return level.isClientSide ? null : createTickerHelper(type, Firebox.TYPE.get(), FireboxBlockEntity::serverTick);
    }

    @Override protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (!stack.is(Firebox.FUEL) || !(level.getBlockEntity(pos) instanceof FireboxBlockEntity be)) return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        if (!level.isClientSide) {
            ItemStack rest = be.fuel.insertItem(0, stack.copy(), false);
            int taken = stack.getCount() - rest.getCount();
            if (taken > 0) {
                stack.consume(taken, player);
                level.playSound(null, pos, SoundEvents.GRAVEL_PLACE, SoundSource.BLOCKS, 0.6F, 0.8F);
            }
        }
        return ItemInteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState old, boolean moved) {
        super.onPlace(state, level, pos, old, moved);
        if (!level.isClientSide && level.getBlockEntity(pos.above()) instanceof BasinBlockEntity basin) basin.notifyChangeOfContents();  // like the Blaze Burner
    }

    @Override protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState now, boolean moved) {
        if (!state.is(now.getBlock()) && level.getBlockEntity(pos) instanceof FireboxBlockEntity be)
            Containers.dropItemStack(level, pos.getX(), pos.getY(), pos.getZ(), be.fuel.getStackInSlot(0));
        super.onRemove(state, level, pos, now, moved);
    }

    @Override public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource r) {
        if (!state.getValue(BlockStateProperties.LIT)) return;
        boolean hot = hot(state);
        if (r.nextInt(10) == 0) level.playLocalSound(pos, SoundEvents.CAMPFIRE_CRACKLE, SoundSource.BLOCKS, 0.6F, hot ? 0.7F : 1.0F, false);
        for (int i = 0; i < (hot ? 2 : 1); i++) {
            var side = net.minecraft.core.Direction.Plane.HORIZONTAL.getRandomDirection(r);
            double across = r.nextDouble() * 0.6 - 0.3;
            level.addParticle(hot ? ParticleTypes.FLAME : ParticleTypes.SMOKE, pos.getX() + 0.5 + side.getStepX() * 0.53 + side.getStepZ() * across,
                pos.getY() + 0.25 + r.nextDouble() * 0.3, pos.getZ() + 0.5 + side.getStepZ() * 0.53 + side.getStepX() * across, 0, 0.01, 0);
        }
    }
}
