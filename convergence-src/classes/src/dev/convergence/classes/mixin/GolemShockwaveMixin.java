package dev.convergence.classes.mixin;

import dev.convergence.classes.Bosses;
import net.mcreator.throwback.procedures.RedstoneGolemOnEntityTickUpdateProcedure;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

/** The Golem gives back a fifth of what it blocked, without an end: strong gear killed its owner with one wave. */
@Mixin(RedstoneGolemOnEntityTickUpdateProcedure.class)
abstract class GolemShockwaveMixin {
    @ModifyArg(method = "execute", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;hurt(Lnet/minecraft/world/damagesource/DamageSource;F)Z"))
    private static float classes$cap(float amount) { return Math.min(amount, Bosses.SHOCKWAVE); }
}
