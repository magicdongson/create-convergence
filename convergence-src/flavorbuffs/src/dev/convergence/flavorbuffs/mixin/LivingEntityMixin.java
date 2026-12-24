package dev.convergence.flavorbuffs.mixin;

import dev.convergence.flavorbuffs.Stacking;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** A meal adds time to the buffs that are still active (Stacking). */
@Mixin(LivingEntity.class)
abstract class LivingEntityMixin {
    @Inject(method = "completeUsingItem", at = @At("HEAD"))
    private void flavorbuffs$begin(CallbackInfo ci) { Stacking.begin((LivingEntity) (Object) this); }

    @Inject(method = "completeUsingItem", at = @At("RETURN"))
    private void flavorbuffs$end(CallbackInfo ci) { Stacking.end((LivingEntity) (Object) this); }

    @ModifyVariable(method = "addEffect(Lnet/minecraft/world/effect/MobEffectInstance;Lnet/minecraft/world/entity/Entity;)Z", at = @At("HEAD"), argsOnly = true)
    private MobEffectInstance flavorbuffs$served(MobEffectInstance e) { return Stacking.served((LivingEntity) (Object) this, e); }

    @ModifyArg(method = "addEatEffect", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;addEffect(Lnet/minecraft/world/effect/MobEffectInstance;)Z"))
    private MobEffectInstance flavorbuffs$infused(MobEffectInstance e) { return Stacking.infused((LivingEntity) (Object) this, e); }
}
