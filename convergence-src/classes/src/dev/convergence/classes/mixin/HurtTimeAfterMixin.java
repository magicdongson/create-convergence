package dev.convergence.classes.mixin;

import dev.convergence.classes.Combat;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Runs after Throwback's change and puts the number back, except for shots of Throwback's own weapons, whose pellets are meant to hit together. */
@Mixin(value = LivingEntity.class, priority = 1500)
abstract class HurtTimeAfterMixin {
    @Inject(method = "hurt", at = @At("RETURN"))
    private void classes$restore(DamageSource source, float amount, CallbackInfoReturnable<Boolean> cir) {
        var me = (LivingEntity) (Object) this;
        if (cir.getReturnValue() && !Combat.throwbackShot(source.getDirectEntity())) me.invulnerableTime = Combat.hurtTime(me);
    }
}
