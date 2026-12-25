package dev.convergence.nexus.mixin;

import dev.convergence.nexus.compat.SortedCompat;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Sorted's floating icons stay off vaults and silos: those are walls of blocks that hold a bit of everything. Search and storing still know them. */
@Pseudo
@Mixin(targets = "com.sorted.client.ContainerGlanceManager", remap = false)
abstract class SortedGlanceMixin {
    @Inject(method = "isModdedGlanceable", at = @At("HEAD"), cancellable = true, require = 0, remap = false)
    private static void nexus$noVaults(net.minecraft.world.level.Level level, com.sorted.cache.WorldContainerCache cache, String dim, net.minecraft.core.BlockPos pos,
            net.minecraft.world.level.block.Block block, com.sorted.config.ModConfig config, CallbackInfoReturnable<Boolean> ci) {
        if (SortedCompat.isVault(block)) ci.setReturnValue(false);
    }
}
