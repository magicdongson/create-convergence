package dev.convergence.builderlinks.mixin;

import dev.convergence.builderlinks.Panes;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Panes, bars, fences and walls reach for anything with a full side. A water wheel has one for the game and none for the eye.
 * This is the game's own list of such blocks (leaves, pumpkins, shulker boxes), which all of them ask, so one tag serves them all.
 */
@Mixin(Block.class)
abstract class BlockConnectionMixin {
    @Inject(method = "isExceptionForConnection", at = @At("HEAD"), cancellable = true)
    private static void links$movingParts(BlockState state, CallbackInfoReturnable<Boolean> cir) {
        if (state.is(Panes.IGNORED)) cir.setReturnValue(true);
    }
}
