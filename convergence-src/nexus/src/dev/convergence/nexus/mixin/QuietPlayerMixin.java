package dev.convergence.nexus.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import dev.convergence.nexus.Quiet;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.stats.Stat;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ServerPlayer.class)
abstract class QuietPlayerMixin {
    @WrapMethod(method = "doCloseContainer")
    private void nexus$close(Operation<Void> close) {
        ServerPlayer p = (ServerPlayer) (Object) this;
        Quiet.closeStart(p);
        try { close.call(); } finally { Quiet.closeEnd(p); }
    }

    /** "Chests opened" counts chests the player opened. */
    @Inject(method = "awardStat", at = @At("HEAD"), cancellable = true)
    private void nexus$noStat(Stat<?> stat, int n, CallbackInfo ci) { if (Quiet.opens((ServerPlayer) (Object) this)) ci.cancel(); }
}
