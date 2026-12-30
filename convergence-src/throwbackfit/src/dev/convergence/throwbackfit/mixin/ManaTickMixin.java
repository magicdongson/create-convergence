package dev.convergence.throwbackfit.mixin;

import net.minecraft.world.entity.player.Player;
import net.mcreator.throwback.procedures.ManaRegenProcedureProcedure;
import net.neoforged.neoforge.event.tick.EntityTickEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Mana belongs to players. It gave every zombie, arrow and dropped item a player's data, changed it each tick and saved it with the world. */
@Mixin(value = ManaRegenProcedureProcedure.class, remap = false)
abstract class ManaTickMixin {
    @Inject(method = "onEntityTick", at = @At("HEAD"), cancellable = true, remap = false)
    private static void throwbackfit$guard(EntityTickEvent.Pre e, CallbackInfo ci) { if (!(e.getEntity() instanceof Player)) ci.cancel(); }
}
