package dev.convergence.classes.mixin;

import net.mcreator.throwback.network.ThrowbackModVariables;
import net.mcreator.throwback.procedures.EndPortalProgressionBlockProcedure;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** The way to the End needs no Hellmuncher, neither for players nor for anything else that passes a portal. */
@Mixin(EndPortalProgressionBlockProcedure.class)
abstract class EndPortalMixin {
    @Redirect(method = "execute*", at = @At(value = "FIELD", opcode = Opcodes.GETFIELD, target = "Lnet/mcreator/throwback/network/ThrowbackModVariables$MapVariables;hellmuncherDefeated:Z"))
    private static boolean classes$open(ThrowbackModVariables.MapVariables world) { return true; }
}
