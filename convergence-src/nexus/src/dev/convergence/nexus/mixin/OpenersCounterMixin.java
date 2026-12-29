package dev.convergence.nexus.mixin;

import dev.convergence.nexus.Quiet;
import dev.convergence.nexus.module.StorageModule;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.ContainerOpenersCounter;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Keeps the lid of a chest up while someone looks into it through Nexus, and down while Sorted only reads it (see {@link Quiet}). */
@Mixin(ContainerOpenersCounter.class)
abstract class OpenersCounterMixin {
    @Inject(method = "recheckOpeners", at = @At("HEAD"))
    private void nexus$lend(Level level, BlockPos pos, BlockState state, CallbackInfo ci) { StorageModule.lend(level); }

    @Inject(method = "recheckOpeners", at = @At("RETURN"))
    private void nexus$takeBack(Level level, BlockPos pos, BlockState state, CallbackInfo ci) { StorageModule.takeBack(); }

    @Inject(method = "incrementOpeners", at = @At("HEAD"), cancellable = true)
    private void nexus$quietOpen(Player p, Level level, BlockPos pos, BlockState state, CallbackInfo ci) {
        if (!Quiet.opens(p)) return;
        Quiet.proof(pos);
        ci.cancel();
    }

    @Inject(method = "decrementOpeners", at = @At("HEAD"), cancellable = true)
    private void nexus$quietClose(Player p, Level level, BlockPos pos, BlockState state, CallbackInfo ci) { if (Quiet.closes(p)) ci.cancel(); }

    @Inject(method = "getPlayersWithContainerOpen", at = @At("RETURN"), cancellable = true)
    private void nexus$notCounted(Level level, BlockPos pos, CallbackInfoReturnable<List<Player>> cir) {
        if (cir.getReturnValue().stream().anyMatch(Quiet::looks)) cir.setReturnValue(cir.getReturnValue().stream().filter(p -> !Quiet.looks(p)).toList());
    }
}
