package dev.convergence.nexus.mixin;

import dev.convergence.nexus.Quiet;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.entity.ShulkerBoxBlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** A shulker box counts its viewers by itself. */
@Mixin(ShulkerBoxBlockEntity.class)
abstract class QuietShulkerMixin {
    @Inject(method = "startOpen", at = @At("HEAD"), cancellable = true)
    private void nexus$open(Player p, CallbackInfo ci) {
        if (!Quiet.opens(p)) return;
        Quiet.proof(((ShulkerBoxBlockEntity) (Object) this).getBlockPos());
        ci.cancel();
    }

    @Inject(method = "stopOpen", at = @At("HEAD"), cancellable = true)
    private void nexus$close(Player p, CallbackInfo ci) { if (Quiet.closes(p)) ci.cancel(); }
}
