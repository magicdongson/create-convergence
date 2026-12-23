package dev.convergence.wildorchard;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockState;

/** Leaves of a planted fruit tree. They keep growing blossoms on their underside, never two next to each other. */
public final class FruitLeavesBlock extends LeavesBlock {
    private final Fruit fruit;

    public FruitLeavesBlock(Properties properties, Fruit fruit) {
        super(properties);
        this.fruit = fruit;
    }

    @Override public MapCodec<FruitLeavesBlock> codec() { return simpleCodec(p -> new FruitLeavesBlock(p, fruit)); }

    /** Leaves put down by a player are decoration and stay bare. */
    @Override protected boolean isRandomlyTicking(BlockState state) { return !state.getValue(PERSISTENT); }

    @Override protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        super.randomTick(state, level, pos, random);
        if (!level.getBlockState(pos).is(this) || random.nextInt(Config.BLOSSOMING.get()) != 0) return;
        BlockPos below = pos.below();
        if (!level.isEmptyBlock(below) || level.getRawBrightness(below, 0) < 9) return;
        for (BlockPos p : BlockPos.betweenClosed(below.offset(-1, -1, -1), below.offset(1, 1, 1)))
            if (level.getBlockState(p).getBlock() instanceof HangingFruitBlock) return;
        level.setBlockAndUpdate(below, fruit.hanging.get().defaultBlockState());
    }

    @Override public int getFlammability(BlockState state, BlockGetter level, BlockPos pos, Direction side) { return 60; }
    @Override public int getFireSpreadSpeed(BlockState state, BlockGetter level, BlockPos pos, Direction side) { return 30; }
}
