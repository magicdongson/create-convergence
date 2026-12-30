package dev.convergence.classes.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Rules of Throwback that this mod replaces (Combat, Mana, Bosses) or that the pack does not want (stronger netherite armor). */
@Mixin(targets = {
        "net.mcreator.throwback.procedures.BossHpScalerProcedure",
        "net.mcreator.throwback.procedures.ManaRegenProcedureProcedure",
        "net.mcreator.throwback.procedures.CriticalStateOnEffectActiveTickProcedure",
        "net.mcreator.throwback.procedures.LifestealHealingProcedure",
        "net.mcreator.throwback.procedures.HealthToHeadProcedure",
        "net.mcreator.throwback.procedures.NetheriteArmorAttributeProcedure"})
abstract class SilencedMixin {
    @Inject(method = {"onEntitySpawned", "onEntityTick", "onEntityAttacked", "addAttributeModifier"}, at = @At("HEAD"), cancellable = true)
    private static void classes$off(CallbackInfo ci) { ci.cancel(); }
}
