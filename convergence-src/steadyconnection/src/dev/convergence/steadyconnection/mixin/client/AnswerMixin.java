package dev.convergence.steadyconnection.mixin.client;

import net.minecraft.client.multiplayer.ClientCommonPacketListenerImpl;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.common.ClientboundKeepAlivePacket;
import net.minecraft.network.protocol.common.ServerboundKeepAlivePacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Minecraft holds the answer back while its window hangs in Windows' message queue for more than 0.2 s, and throws it away after a minute.
 *  The question arrives on the network thread, so it can be answered there at once, whatever the window does. */
@Mixin(ClientCommonPacketListenerImpl.class)
abstract class AnswerMixin {
    @Shadow public abstract void send(Packet<?> packet);

    @Inject(method = "handleKeepAlive", at = @At("HEAD"), cancellable = true)
    private void steadyconnection$answer(ClientboundKeepAlivePacket question, CallbackInfo ci) {
        send(new ServerboundKeepAlivePacket(question.getId()));
        ci.cancel();
    }
}
