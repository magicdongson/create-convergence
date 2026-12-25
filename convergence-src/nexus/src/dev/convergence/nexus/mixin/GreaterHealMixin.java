package dev.convergence.nexus.mixin;

import dev.convergence.nexus.MagicHeal;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** Iron's Greater Heal: heals every body part completely. */
@Pseudo
@Mixin(targets = {"io.redspace.ironsspellbooks.spells.holy.GreaterHealSpell"}, remap = false)
abstract class GreaterHealMixin {
    @Redirect(method = {"onCast"}, remap = false,
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;heal(F)V", remap = false))
    private void nexus$limbs(LivingEntity target, float amount) { MagicHeal.heal(target, amount, MagicHeal.Kind.FULL); }
}
