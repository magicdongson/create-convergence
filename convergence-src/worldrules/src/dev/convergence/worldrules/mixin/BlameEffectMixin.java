package dev.convergence.worldrules.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.convergence.worldrules.Blame;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** While an effect acts, what it does is the work of who put it there. See Blame. */
@Mixin(MobEffectInstance.class)
public abstract class BlameEffectMixin {
    @WrapOperation(method = "tick", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/effect/MobEffect;applyEffectTick(Lnet/minecraft/world/entity/LivingEntity;I)Z"))
    private boolean worldrules$act(MobEffect effect, LivingEntity on, int amplifier, Operation<Boolean> act) {
        boolean[] stays = {true};
        Blame.act((MobEffectInstance) (Object) this, on, () -> stays[0] = act.call(effect, on, amplifier));
        return stays[0];
    }
}
