package dev.convergence.steadyconnection.mixin.client;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import dev.convergence.steadyconnection.Client;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Minecraft.class)
abstract class FramesMixin {
    @Inject(method = "runTick", at = @At("HEAD"))
    private void steadyconnection$frame(boolean tick, CallbackInfo ci) { Client.frame((Minecraft) (Object) this); }

    @ModifyReturnValue(method = "getFramerateLimit", at = @At("RETURN"))
    private int steadyconnection$background(int limit) { return Client.limit(limit); }
}
