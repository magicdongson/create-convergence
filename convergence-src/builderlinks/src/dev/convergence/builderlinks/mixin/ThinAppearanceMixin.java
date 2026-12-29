package dev.convergence.builderlinks.mixin;

import dev.convergence.builderlinks.Thin;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import xfacthd.framedblocks.api.block.IFramedBlock;
import xfacthd.framedblocks.common.data.appearance.AppearanceHelper;

/** A pane in a frame joins with panes, and no longer with whole glass. */
@Mixin(AppearanceHelper.class)
abstract class ThinAppearanceMixin {
    @Inject(method = "getAppearance(Lxfacthd/framedblocks/api/block/IFramedBlock;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/BlockGetter;Lnet/minecraft/core/BlockPos;Lnet/minecraft/core/Direction;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/core/BlockPos;)Lnet/minecraft/world/level/block/state/BlockState;", at = @At("RETURN"), cancellable = true)
    private static void links$pane(IFramedBlock block, BlockState state, BlockGetter level, BlockPos pos, Direction side, BlockState asking, BlockPos from, CallbackInfoReturnable<BlockState> cir) {
        if (from == null) return;
        var be = Thin.at(level, pos);
        BlockState pane = be == null ? null : Thin.appearance(be, pos, from);
        if (pane != null) { cir.setReturnValue(pane); return; }
        var parts = Thin.parts(be);
        if (parts != null && cir.getReturnValue() != null) for (var p : parts)
            if (p.thin() && cir.getReturnValue() == be.getCamo(p.shape()).getContent().getAppearanceState()) cir.setReturnValue(Blocks.AIR.defaultBlockState());
    }
}
