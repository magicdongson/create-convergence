package dev.convergence.nexus.mixin;

import dev.convergence.nexus.Belt;
import net.minecraft.client.Minecraft;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** A number key goes back to the hotbar, also to the place that was selected before the tool slot. */
@Mixin(Minecraft.class)
abstract class HotbarKeysMixin {
    @Inject(method = "handleKeybinds", at = @At(value = "FIELD", target = "Lnet/minecraft/world/entity/player/Inventory;selected:I", opcode = Opcodes.PUTFIELD))
    private void nexus$number(CallbackInfo ci) { Belt.select(((Minecraft) (Object) this).player, -1); }
}
