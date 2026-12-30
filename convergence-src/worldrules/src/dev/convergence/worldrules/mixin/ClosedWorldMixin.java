package dev.convergence.worldrules.mixin;

import net.minecraft.server.level.ServerChunkCache;
import net.minecraft.server.level.ServerLevel;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * A world that has closed takes no more chunk work from other threads. Mods that load chunks ahead can keep a request for the world that was left and
 * hand it in from the next world's thread; the chunk system answers that with an exception, which ended the game.
 */
@Mixin(ServerChunkCache.class)
abstract class ClosedWorldMixin {
    @Shadow @Final Thread mainThread;
    @Shadow @Final public ServerLevel level;

    @Inject(method = "runDistanceManagerUpdates", at = @At("HEAD"), cancellable = true)
    private void worldrules$closed(CallbackInfoReturnable<Boolean> cir) {
        if (Thread.currentThread() != mainThread && level.getServer().isStopped()) cir.setReturnValue(false);
    }
}
