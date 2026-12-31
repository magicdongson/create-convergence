package dev.convergence.combine.mixin;

import dev.convergence.combine.FusedGun;
import io.redspace.irons_artifice.client.InputHandler;
import io.redspace.irons_artifice.network.packets.ServerboundOpenModifierMenuPacket;
import net.minecraft.client.player.LocalPlayer;
import net.neoforged.neoforge.network.PacketDistributor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Iron's Artifice asks for its own gun before it sends the key on. */
@Mixin(value = InputHandler.class, remap = false)
public class GunMenuKeyMixin {
    @Inject(method = "tryOpenModifierMenu", at = @At("HEAD"), cancellable = true)
    private static void combine$ours(LocalPlayer player, CallbackInfoReturnable<Boolean> cir) {
        if (!(player.getMainHandItem().getItem() instanceof FusedGun)) return;
        PacketDistributor.sendToServer(ServerboundOpenModifierMenuPacket.INSTANCE);
        cir.setReturnValue(true);
    }
}
