package dev.convergence.shaderfixes.mixin;

import java.util.function.BiConsumer;
import org.betterx.bclib.api.v2.datafixer.DataFixerAPI;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** BCLib's "Guardian detected an incompatible World" screen: answer it automatically with "Create Backup before
 *  applying Fixes" (backup, then patch), so a world opens without the prompt after BetterNether/BetterEnd updates.
 *  BCLib's own config can only turn patching off, which leaves the world unpatched. */
@Mixin(value = DataFixerAPI.class, remap = false)
public abstract class BclibAutoFixMixin {
    @Inject(method = "showBackupWarning", at = @At("HEAD"), cancellable = true)
    private static void convergence$autoApply(String levelId, BiConsumer<Boolean, Boolean> whenFinished, CallbackInfo ci) {
        whenFinished.accept(true, true);   // (create backup, apply fixes)
        ci.cancel();
    }
}
