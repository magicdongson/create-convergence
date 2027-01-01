package dev.convergence.packpolish.mixin.backpacked;

import com.mrcrayfish.backpacked.client.gui.screen.widget.AugmentPopupMenu;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/** Ballast was a joke that only showed with three keys held. It does something now, so it stands with the others. */
@Mixin(value = AugmentPopupMenu.class, remap = false)
abstract class AugmentPopupMenuMixin {
    @ModifyVariable(method = "<init>", at = @At("HEAD"), argsOnly = true)
    private static boolean packpolish$all(boolean hidden) { return true; }
}
