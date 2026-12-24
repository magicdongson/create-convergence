package dev.convergence.nexus.mixin;

import dev.convergence.nexus.module.StorageModule;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.ContainerOpenersCounter;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Keeps the lid of a chest up while someone looks into it through Nexus. */
@Mixin(ContainerOpenersCounter.class)
abstract class OpenersCounterMixin {
    @Inject(method = "recheckOpeners", at = @At("HEAD"))
    private void nexus$lend(Level level, BlockPos pos, BlockState state, CallbackInfo ci) { StorageModule.lend(level); }

    @Inject(method = "recheckOpeners", at = @At("RETURN"))
    private void nexus$takeBack(Level level, BlockPos pos, BlockState state, CallbackInfo ci) { StorageModule.takeBack(); }
}
