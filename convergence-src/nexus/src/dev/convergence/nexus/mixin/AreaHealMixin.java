package dev.convergence.nexus.mixin;

import dev.convergence.nexus.MagicHeal;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** Iron's Healing Circle and Cloud of Regeneration: also for all injured body parts. */
@Pseudo
@Mixin(targets = {"io.redspace.ironsspellbooks.entity.spells.HealingAoe", "io.redspace.ironsspellbooks.spells.holy.CloudOfRegenerationSpell"}, remap = false)
abstract class AreaHealMixin {
    @Redirect(method = {"applyEffect", "lambda$onCast$0"}, remap = false,
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;heal(F)V", remap = false))
    private void nexus$limbs(LivingEntity target, float amount) { MagicHeal.heal(target, amount, MagicHeal.Kind.ALL); }
}
