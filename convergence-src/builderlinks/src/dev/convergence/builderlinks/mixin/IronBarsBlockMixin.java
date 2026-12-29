package dev.convergence.builderlinks.mixin;

import dev.convergence.builderlinks.Panes;
import dev.convergence.builderlinks.Thin;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.IronBarsBlock;
import net.minecraft.world.level.block.PipeBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** A side that the wrench cut stays cut when the blocks around change, and is forgotten with the pane. */
@Mixin(IronBarsBlock.class)
abstract class IronBarsBlockMixin extends Block {
    private IronBarsBlockMixin(Properties p) { super(p); }

    @Inject(method = "updateShape", at = @At("RETURN"), cancellable = true)
    private void links$stayCut(BlockState state, Direction side, BlockState ns, LevelAccessor level, BlockPos pos, BlockPos npos, CallbackInfoReturnable<BlockState> cir) {
        if (!side.getAxis().isHorizontal() || !(level instanceof Level l)) return;
        BlockState s = cir.getReturnValue();
        var p = PipeBlock.PROPERTY_BY_DIRECTION.get(side);
        if (!s.is(this)) return;
        boolean on = (s.getValue(p) || Thin.meetsPane(l, npos, side.getOpposite())) && !Panes.isCut(l, pos, side);
        if (on != s.getValue(p)) cir.setReturnValue(s.setValue(p, on));
    }

    @Inject(method = "getStateForPlacement", at = @At("RETURN"), cancellable = true)
    private void links$toFrames(BlockPlaceContext ctx, CallbackInfoReturnable<BlockState> cir) {
        BlockState s = cir.getReturnValue();
        if (s == null || !s.is(this)) return;
        for (Direction d : Direction.Plane.HORIZONTAL) if (!s.getValue(PipeBlock.PROPERTY_BY_DIRECTION.get(d)) && Thin.meetsPane(ctx.getLevel(), ctx.getClickedPos().relative(d), d.getOpposite())) s = s.setValue(PipeBlock.PROPERTY_BY_DIRECTION.get(d), true);
        cir.setReturnValue(s);
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState now, boolean moved) {
        super.onRemove(state, level, pos, now, moved);
        if (!now.is(this)) Panes.forget(level, pos);
    }
}
