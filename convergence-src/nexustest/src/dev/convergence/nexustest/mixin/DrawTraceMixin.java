package dev.convergence.nexustest.mixin;

import com.mojang.blaze3d.platform.GlStateManager;
import dev.convergence.nexustest.DrawTrace;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = GlStateManager.class, remap = false)
abstract class DrawTraceMixin {
    @Inject(method = "_drawElements", at = @At("HEAD")) private static void test$before(CallbackInfo ci) { if (DrawTrace.on) DrawTrace.at(true); }
    @Inject(method = "_drawElements", at = @At("RETURN")) private static void test$after(CallbackInfo ci) { if (DrawTrace.on) DrawTrace.at(false); }
}
