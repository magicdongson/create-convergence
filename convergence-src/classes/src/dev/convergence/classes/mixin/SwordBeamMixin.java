package dev.convergence.classes.mixin;

import dev.convergence.classes.Combat;
import net.bettercombat.network.Packets;
import net.bettercombat.network.ServerNetwork;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** A blow of Better Combat is no swing for the game, so the swords that send a beam with each swing sent none. */
@Mixin(value = ServerNetwork.class, remap = false)
abstract class SwordBeamMixin {
    @Inject(method = "handleAttackRequest", at = @At("HEAD"))
    private static void classes$beam(Packets.C2S_AttackRequest request, MinecraftServer server, ServerPlayer player, ServerGamePacketListenerImpl handler, CallbackInfo ci) { server.execute(() -> Combat.beam(player)); }
}
