package dev.convergence.steadyconnection.mixin;

import dev.convergence.steadyconnection.SteadyConnection;
import net.minecraft.Util;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.common.ClientboundKeepAlivePacket;
import net.minecraft.server.network.ServerCommonPacketListenerImpl;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Asks often and waits long. Minecraft has one number for both. Packet Fixer raises it to 120 s, but the server still closes a connection that is
 *  silent for 30 s: a game that stood still that long was dropped before it was ever asked. */
@Mixin(ServerCommonPacketListenerImpl.class)
abstract class KeepAliveMixin {
    @Shadow @Final private static Component TIMEOUT_DISCONNECTION_MESSAGE;
    @Shadow private long keepAliveTime;
    @Shadow private boolean keepAlivePending;
    @Shadow private long keepAliveChallenge;

    @Shadow protected abstract boolean isSingleplayerOwner();
    @Shadow private boolean checkIfClosed(long now) { throw new AssertionError(); }
    @Shadow public abstract void send(Packet<?> packet);
    @Shadow public abstract void disconnect(Component reason);

    @Inject(method = "keepConnectionAlive", at = @At("HEAD"), cancellable = true)
    private void steadyconnection$ask(CallbackInfo ci) {
        ci.cancel();
        if (isSingleplayerOwner()) return;
        long now = Util.getMillis(), waited = now - keepAliveTime;
        if (keepAlivePending) {
            if (waited >= SteadyConnection.timeout()) disconnect(TIMEOUT_DISCONNECTION_MESSAGE);
        } else if (waited >= SteadyConnection.every() && checkIfClosed(now)) {
            keepAlivePending = true;
            keepAliveTime = keepAliveChallenge = now;
            send(new ClientboundKeepAlivePacket(now));
        }
    }
}
