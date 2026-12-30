package dev.convergence.classes.mixin;

import dev.convergence.classes.Combat;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Runs before Throwback's change of the time a mob cannot be hurt (lower priority, so it stands before it) and keeps the game's own number. */
@Mixin(value = LivingEntity.class, priority = 500)
abstract class HurtTimeBeforeMixin {
    @Inject(method = "hurt", at = @At("RETURN"))
    private void classes$keep(DamageSource source, float amount, CallbackInfoReturnable<Boolean> cir) {
        var me = (LivingEntity) (Object) this;
        Combat.hurtTime(me, me.invulnerableTime);
    }
}
