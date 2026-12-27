package dev.convergence.terminal.mixin;

import com.simibubi.create.foundation.blockEntity.IMultiBlockEntityContainer;
import dev.convergence.terminal.Batch;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** See {@link Batch}. */
@Pseudo
@Mixin(targets = "com.hlysine.create_connected.content.itemsilo.ItemSiloBlockEntity", remap = false)
public abstract class SiloMixin {
    @Shadow protected abstract void updateComparators();

    @Inject(method = "updateComparators", at = @At("HEAD"), cancellable = true)
    private void brassterminal$once(CallbackInfo ci) {
        Object main = ((IMultiBlockEntityContainer) this).getController();
        if (Batch.later(main == null ? this : main, this::updateComparators)) ci.cancel();
    }
}
