package dev.convergence.nexus.mixin;

import dev.convergence.nexus.compat.SortedCompat;
import java.util.List;
import net.minecraft.world.inventory.AbstractContainerMenu;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Sorted can hand a finished plan to a server that knows how to carry it out. With Nexus the server does. */
@Pseudo
@Mixin(targets = "com.sorted.client.addon.ServerSort", remap = false)
abstract class SortedServerMixin {
    @SuppressWarnings({"unchecked", "rawtypes"})
    @Inject(method = "ask", at = @At("HEAD"), cancellable = true, require = 0, remap = false)
    private static void nexus$ask(AbstractContainerMenu menu, List slots, List now, List want, boolean inventory, Runnable clicks, CallbackInfoReturnable<Boolean> ci) {
        if (SortedCompat.ask(menu, slots, now, want, clicks)) ci.setReturnValue(true);
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    @Inject(method = "askQuickMoves", at = @At("HEAD"), cancellable = true, require = 0, remap = false)
    private static void nexus$quick(AbstractContainerMenu menu, List slots, Runnable clicks, CallbackInfoReturnable<Boolean> ci) {
        if (SortedCompat.askQuick(menu, slots, clicks)) ci.setReturnValue(true);
    }
}
