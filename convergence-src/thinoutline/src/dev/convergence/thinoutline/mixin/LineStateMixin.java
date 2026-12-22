package dev.convergence.thinoutline.mixin;

import dev.convergence.thinoutline.ThinOutline;
import java.util.OptionalDouble;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(targets = "net.minecraft.client.renderer.RenderStateShard$LineStateShard", remap = false)
abstract class LineStateMixin {
    @Inject(method = "lambda$new$0", at = @At("TAIL"), remap = false)
    private static void thinoutline$width(OptionalDouble width, CallbackInfo ci) {
        if (width.isEmpty()) {
            ThinOutline.apply();
        }
    }
}
