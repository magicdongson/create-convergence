package dev.convergence.classes.mixin;

import net.mcreator.throwback.network.ThrowbackModVariables;
import net.mcreator.throwback.procedures.FrightenerEntityDiesProcedure;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** No word about a portal that was never closed. The world still remembers the kill, which other things of Throwback read. */
@Mixin(FrightenerEntityDiesProcedure.class)
abstract class FrightenerDeathMixin {
    @Redirect(method = "execute*", at = @At(value = "FIELD", opcode = Opcodes.GETFIELD, target = "Lnet/mcreator/throwback/network/ThrowbackModVariables$MapVariables;frightenerDefeated:Z"))
    private static boolean classes$open(ThrowbackModVariables.MapVariables world) { return true; }
}
