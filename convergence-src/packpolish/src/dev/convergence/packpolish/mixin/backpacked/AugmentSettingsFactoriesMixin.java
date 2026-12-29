package dev.convergence.packpolish.mixin.backpacked;

import com.mrcrayfish.backpacked.client.augment.AugmentMenuFactory;
import com.mrcrayfish.backpacked.client.augment.AugmentSettingsFactories;
import com.mrcrayfish.backpacked.common.augment.AugmentType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** The two augments with a new effect have nothing to set. */
@Mixin(value = AugmentSettingsFactories.class, remap = false)
abstract class AugmentSettingsFactoriesMixin {
    @Inject(method = "registerFactory", at = @At("HEAD"), cancellable = true)
    private static void packpolish$none(AugmentType<?> type, AugmentMenuFactory<?> factory, CallbackInfo ci) {
        String id = type.id().toString();
        if (id.equals("augmented:crafting") || id.equals("augmented:stealing")) ci.cancel();
    }
}
