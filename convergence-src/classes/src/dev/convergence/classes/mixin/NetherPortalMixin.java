package dev.convergence.classes.mixin;

import net.mcreator.throwback.network.ThrowbackModVariables;
import net.mcreator.throwback.procedures.PortalsProcedure;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** The way to the Nether needs no Frightener. The rule beside it, that magic missiles stay in their world, stays. */
@Mixin(PortalsProcedure.class)
abstract class NetherPortalMixin {
    @Redirect(method = "execute*", at = @At(value = "FIELD", opcode = Opcodes.GETFIELD, target = "Lnet/mcreator/throwback/network/ThrowbackModVariables$MapVariables;frightenerDefeated:Z"))
    private static boolean classes$open(ThrowbackModVariables.MapVariables world) { return true; }
}
