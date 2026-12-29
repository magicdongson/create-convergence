package dev.convergence.builderlinks.mixin;

import dev.convergence.builderlinks.Panes;
import dev.convergence.builderlinks.Thin;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import xfacthd.framedblocks.api.block.IFramedBlock;
import xfacthd.framedblocks.api.block.blockentity.FramedBlockEntity;

/** A framed block with a pane on it is as thin to the touch as it looks. Several framed blocks have a shape method of their own, so this asks where all of them are asked. */
@Mixin(BlockBehaviour.BlockStateBase.class)
abstract class FramedShapeMixin {
    @Shadow protected abstract BlockState asState();

    @Inject(method = "getShape(Lnet/minecraft/world/level/BlockGetter;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/phys/shapes/CollisionContext;)Lnet/minecraft/world/phys/shapes/VoxelShape;", at = @At("RETURN"), cancellable = true)
    private void links$thin(BlockGetter level, BlockPos pos, CollisionContext ctx, CallbackInfoReturnable<VoxelShape> cir) {
        if (!(asState().getBlock() instanceof IFramedBlock) || cir.getReturnValue().isEmpty() || !(level.getBlockEntity(pos) instanceof FramedBlockEntity be) || be.getBlockState() != asState()) return;
        VoxelShape s = Thin.shape(level, pos, be);
        if (s != null) cir.setReturnValue(s);
    }

    @Inject(method = "onRemove", at = @At("RETURN"))
    private void links$forget(Level level, BlockPos pos, BlockState now, boolean moved, CallbackInfo ci) {
        if (asState().getBlock() instanceof IFramedBlock && !now.is(asState().getBlock())) Panes.forget(level, pos);
    }
}
