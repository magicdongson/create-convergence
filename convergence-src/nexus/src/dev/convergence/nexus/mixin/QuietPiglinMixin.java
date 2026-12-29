package dev.convergence.nexus.mixin;

import dev.convergence.nexus.Quiet;
import net.minecraft.world.entity.monster.piglin.PiglinAi;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Piglins only mind a chest that is really opened. */
@Mixin(PiglinAi.class)
abstract class QuietPiglinMixin {
    @Inject(method = "angerNearbyPiglins", at = @At("HEAD"), cancellable = true)
    private static void nexus$look(Player p, boolean mustSee, CallbackInfo ci) { if (Quiet.opens(p)) ci.cancel(); }
}
