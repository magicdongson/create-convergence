package dev.convergence.nexus.mixin;

import dev.convergence.nexus.NexusMenu;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.level.block.Block;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Sorted notes which menu a modded block opens. A crate opened as a Nexus page was noted as "opens nexus:nexus", and from then on
 * its real menu counted as a stranger: storing nearby and taking from nearby skipped crates, cabinets and the like for good.
 */
@Pseudo
@Mixin(targets = "com.sorted.client.StorageMenus", remap = false)
abstract class SortedLearnMixin {
    @Inject(method = "learnBlock", at = @At("HEAD"), cancellable = true, require = 0, remap = false)
    private static void nexus$notThePage(Block block, AbstractContainerMenu menu, int slots, CallbackInfo ci) { if (menu instanceof NexusMenu) ci.cancel(); }
}
