package dev.convergence.nexus.mixin;

import dev.convergence.nexus.MagicHeal;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** Ars Nouveau's Heal, Iron's Heal and Blessing of Life: also for the most injured body part. */
@Pseudo
@Mixin(targets = {"com.hollingsworth.arsnouveau.common.spell.effect.EffectHeal", "io.redspace.ironsspellbooks.spells.holy.HealSpell", "io.redspace.ironsspellbooks.spells.holy.BlessingOfLifeSpell"}, remap = false)
abstract class HealSpellMixin {
    @Redirect(method = {"onResolveEntity", "onCast"}, remap = false,
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;heal(F)V", remap = false))
    private void nexus$limbs(LivingEntity target, float amount) { MagicHeal.heal(target, amount, MagicHeal.Kind.ONE); }
}
