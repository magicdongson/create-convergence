package dev.convergence.builderlinks.mixin;

import dev.convergence.builderlinks.Thin;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.IronBarsBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import xfacthd.framedblocks.api.block.IFramedBlock;
import xfacthd.framedblocks.api.block.render.CullingHelper;

/** Glass next door hides its face behind the same glass, and a pane covers no whole side. Two panes that meet have no end between them. */
@Mixin(CullingHelper.class)
abstract class ThinCullingMixin {
    @Inject(method = "isSideHidden", at = @At("HEAD"), cancellable = true)
    private static void links$behindPane(BlockGetter level, BlockPos pos, BlockState state, Direction side, CallbackInfoReturnable<Boolean> cir) {
        if (Thin.anyThin(Thin.parts(Thin.at(level, pos.relative(side))))) cir.setReturnValue(false);
    }

    @Inject(method = "hidesNeighborFace", at = @At("HEAD"), cancellable = true)
    private static void links$paneHides(IFramedBlock block, BlockGetter level, BlockPos pos, BlockState state, BlockState other, Direction side, CallbackInfoReturnable<Boolean> cir) {
        if (Thin.anyThin(Thin.parts(Thin.at(level, pos)))) cir.setReturnValue(other.getBlock() instanceof IronBarsBlock && Thin.meetsPane(level, pos, side));
    }
}
