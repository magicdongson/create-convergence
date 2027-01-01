package dev.convergence.firebox.mixin;

import com.simibubi.create.content.processing.basin.BasinBlockEntity;
import dev.convergence.firebox.Alloying;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = BasinBlockEntity.class, remap = false)
public abstract class BasinAlloyMixin {
    @Inject(method = "lazyTick", at = @At("HEAD"), remap = false) // Create leaves it early in most cases
    private void firebox$alloy(CallbackInfo ci) { Alloying.step((BasinBlockEntity) (Object) this); }
}
