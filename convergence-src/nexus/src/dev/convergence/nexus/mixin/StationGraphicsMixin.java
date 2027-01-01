package dev.convergence.nexus.mixin;

import dev.convergence.nexus.client.Stations;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(GuiGraphics.class)
abstract class StationGraphicsMixin {
    @Inject(method = "blit(Lnet/minecraft/resources/ResourceLocation;IIIIII)V", at = @At("HEAD"), cancellable = true)
    private void nexus$ground(ResourceLocation id, int x, int y, int u, int v, int w, int h, CallbackInfo ci) {
        if (Stations.background((GuiGraphics) (Object) this, id, x, y, u, v, w, h, 256, 256)) ci.cancel();
    }

    @Inject(method = "blit(Lnet/minecraft/resources/ResourceLocation;IIFFIIII)V", at = @At("HEAD"), cancellable = true)
    private void nexus$ground(ResourceLocation id, int x, int y, float u, float v, int w, int h, int tw, int th, CallbackInfo ci) {
        if (Stations.background((GuiGraphics) (Object) this, id, x, y, u, v, w, h, tw, th)) ci.cancel();
    }

    @ModifyVariable(method = {"drawString(Lnet/minecraft/client/gui/Font;Ljava/lang/String;IIIZ)I", "drawString(Lnet/minecraft/client/gui/Font;Lnet/minecraft/util/FormattedCharSequence;IIIZ)I"}, at = @At("HEAD"), argsOnly = true, ordinal = 2)
    private int nexus$ink(int colour) { return Stations.ink(colour); }

    @Inject(method = "drawString(Lnet/minecraft/client/gui/Font;Lnet/minecraft/network/chat/Component;IIIZ)I", at = @At("HEAD"), cancellable = true)
    private void nexus$unsaid(Font f, Component c, int x, int y, int colour, boolean shadow, CallbackInfoReturnable<Integer> ci) { if (Stations.unsaid(c)) ci.setReturnValue(x); }
}
