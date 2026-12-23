package dev.convergence.wildorchard;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.BonemealableBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Fruit under a leaf block: blossom, fruitlet, unripe, ripe. On its own tree it blossoms again after picking; in the wild it may come back much later. */
public final class HangingFruitBlock extends Block implements BonemealableBlock {
    public static final IntegerProperty AGE = BlockStateProperties.AGE_3;
    public static final int RIPE = 3;
    private final Fruit fruit;
    private final VoxelShape[] shapes;

    public HangingFruitBlock(Properties properties, Fruit fruit) {
        super(properties);
        this.fruit = fruit;
        double low = 16 - fruit.length - 1.5, wide = fruit == Fruit.CHERRY ? 4 : 3.5;
        shapes = new VoxelShape[]{box(3, 12, 3, 13, 16, 13), box(6, 11, 6, 10, 16, 10), box(5.25, low + 1.5, 5.25, 10.75, 16, 10.75),
            box(8 - wide, low, 8 - wide, 8 + wide, 16, 8 + wide)};
        registerDefaultState(stateDefinition.any().setValue(AGE, 0));
    }

    @Override protected MapCodec<HangingFruitBlock> codec() { return simpleCodec(p -> new HangingFruitBlock(p, fruit)); }
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) { b.add(AGE); }

    @Override protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        var o = state.getOffset(level, pos);
        return shapes[state.getValue(AGE)].move(o.x, o.y, o.z);
    }

    @Override protected boolean propagatesSkylightDown(BlockState state, BlockGetter level, BlockPos pos) { return true; }
    @Override protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) { return level.getBlockState(pos.above()).is(BlockTags.LEAVES); }

    @Override protected BlockState updateShape(BlockState state, Direction side, BlockState other, LevelAccessor level, BlockPos pos, BlockPos otherPos) {
        return side == Direction.UP && !canSurvive(state, level, pos) ? Blocks.AIR.defaultBlockState() : state;
    }

    /** However a ripe wild fruit went, its place is remembered. */
    @Override protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState now, boolean moved) {
        if (level instanceof ServerLevel server && state.getValue(AGE) == RIPE && !now.is(this) && Wild.bearing(level.getBlockState(pos.above())) != null) Regrowth.picked(server, pos);
        super.onRemove(state, level, pos, now, moved);
    }

    @Override protected boolean isRandomlyTicking(BlockState state) { return state.getValue(AGE) < RIPE; }

    @Override protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (level.getRawBrightness(pos, 0) >= 9 && random.nextInt(Config.RIPENING.get()) == 0) level.setBlock(pos, state.cycle(AGE), UPDATE_CLIENTS);
    }

    @Override protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (state.getValue(AGE) != RIPE) return InteractionResult.PASS;
        if (!level.isClientSide) {
            BlockState left = level.getBlockState(pos.above()).is(fruit.leaves.get()) ? defaultBlockState() : Blocks.AIR.defaultBlockState();
            level.setBlock(pos, left, UPDATE_ALL);
            popResource(level, pos, new ItemStack(fruit.item()));
            level.playSound(null, pos, SoundEvents.CAVE_VINES_PICK_BERRIES, SoundSource.BLOCKS, 1, 0.8F + level.random.nextFloat() * 0.4F);
            level.gameEvent(GameEvent.BLOCK_CHANGE, pos, GameEvent.Context.of(player, left));
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override protected void onProjectileHit(Level level, BlockState state, BlockHitResult hit, Projectile projectile) {
        BlockPos pos = hit.getBlockPos();
        if (!level.isClientSide && projectile.mayInteract(level, pos)) level.destroyBlock(pos, true, projectile);
    }

    @Override public ItemStack getCloneItemStack(BlockState state, HitResult target, LevelReader level, BlockPos pos, Player player) { return new ItemStack(fruit.item()); }

    @Override public boolean isValidBonemealTarget(LevelReader level, BlockPos pos, BlockState state) { return state.getValue(AGE) < RIPE; }
    @Override public boolean isBonemealSuccess(Level level, RandomSource random, BlockPos pos, BlockState state) { return true; }
    @Override public void performBonemeal(ServerLevel level, RandomSource random, BlockPos pos, BlockState state) { level.setBlock(pos, state.cycle(AGE), UPDATE_CLIENTS); }
}
