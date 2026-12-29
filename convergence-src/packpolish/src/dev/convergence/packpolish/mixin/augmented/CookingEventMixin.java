package dev.convergence.packpolish.mixin.augmented;

import com.ashrex.augmented.event.CookingEvent;
import java.io.PrintStream;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** Hotpocket wrote a number to the log every second. */
@Mixin(value = CookingEvent.class, remap = false)
abstract class CookingEventMixin {
    @Redirect(method = "storeXP", at = @At(value = "INVOKE", target = "Ljava/io/PrintStream;println(I)V"))
    private static void packpolish$quiet(PrintStream out, int left) {}
}
