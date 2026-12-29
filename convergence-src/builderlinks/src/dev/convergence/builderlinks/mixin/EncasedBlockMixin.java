package dev.convergence.builderlinks.mixin;

import com.kruf.createcopycatcasing.block.CopycatEncasedCogwheelBlock;
import com.kruf.createcopycatcasing.block.CopycatEncasedPipeBlock;
import com.kruf.createcopycatcasing.block.CopycatEncasedShaftBlock;
import com.kruf.createcopycatcasing.copycat.ICopycatEncasedBlock;
import dev.convergence.builderlinks.Frames;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({CopycatEncasedShaftBlock.class, CopycatEncasedCogwheelBlock.class, CopycatEncasedPipeBlock.class})
abstract class EncasedBlockMixin extends Block {
    private EncasedBlockMixin(Properties p) { super(p); }

    @Inject(method = "useItemOn", at = @At("HEAD"), cancellable = true)
    private void links$use(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit, CallbackInfoReturnable<ItemInteractionResult> cir) {
        ItemInteractionResult r = Frames.use(stack, level, pos, player, hand, hit);
        if (r != null) cir.setReturnValue(r);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext ctx) {
        VoxelShape s = Frames.shape(state, level, pos);
        return s != null ? s : super.getShape(state, level, pos, ctx);
    }

    @Inject(method = "getAppearance", at = @At("HEAD"), cancellable = true)
    private void links$appearance(BlockState state, BlockAndTintGetter level, BlockPos pos, Direction side, BlockState asking, BlockPos from, CallbackInfoReturnable<BlockState> cir) {
        var f = Frames.frame(level, pos);
        if (f == null) return;
        BlockState pane = from == null ? null : dev.convergence.builderlinks.Thin.appearance(f, pos, from);
        cir.setReturnValue(pane != null ? pane : Frames.appearance(f, state, side));
    }

    @Inject(method = "hidesNeighborFace", at = @At("HEAD"), cancellable = true)
    private void links$hides(BlockGetter level, BlockPos pos, BlockState state, BlockState neighbour, Direction side, CallbackInfoReturnable<Boolean> cir) {
        if (Frames.framed(ICopycatEncasedBlock.getMaterial(level, pos))) cir.setReturnValue(false);
    }
}
