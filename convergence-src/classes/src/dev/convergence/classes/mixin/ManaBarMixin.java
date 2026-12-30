package dev.convergence.classes.mixin;

import dev.convergence.classes.Classes;
import io.redspace.ironsspellbooks.config.ClientConfigs;
import io.redspace.ironsspellbooks.gui.overlays.ManaBarOverlay;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Iron's bar also shows with a wand of Throwback in hand, as it does with a spell book or staff. */
@Mixin(value = ManaBarOverlay.class, remap = false)
abstract class ManaBarMixin {
    @Inject(method = "shouldShowManaBar", at = @At("HEAD"), cancellable = true)
    private static void classes$wands(Player player, CallbackInfoReturnable<Boolean> cir) {
        if (!player.isSpectator() && ClientConfigs.MANA_BAR_DISPLAY.get() != ManaBarOverlay.Display.Never && player.isHolding(s -> s.is(Classes.USES_MANA))) cir.setReturnValue(true);
    }
}
