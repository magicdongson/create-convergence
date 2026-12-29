package dev.convergence.packpolish.mixin.backpacked;

import com.mrcrayfish.backpacked.common.augment.AugmentType;
import java.util.function.Supplier;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Lootbound works alone, so no menu may say that it needs Funnelling. */
@Mixin(value = AugmentType.class, remap = false)
abstract class AugmentTypeMixin {
    @Shadow @Final private ResourceLocation id;

    @Inject(method = "requires", at = @At("HEAD"), cancellable = true)
    private void packpolish$alone(CallbackInfoReturnable<Supplier<AugmentType<?>>> cir) {
        if (id.getPath().equals("lootbound")) cir.setReturnValue(() -> null);
    }
}
