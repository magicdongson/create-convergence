package dev.convergence.nexus.mixin;

import dev.convergence.nexus.client.BeltClient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import sfiomn.legendarysurvivaloverhaul.config.Config;

/** The body temperature is left of the hotbar: with the left hand as main hand the tool slot is there. */
@Pseudo
@Mixin(targets = "sfiomn.legendarysurvivaloverhaul.client.render.RenderTemperatureGui", remap = false)
abstract class TemperatureHudMixin {
    @ModifyVariable(method = "drawBodyTemperature", at = @At("HEAD"), argsOnly = true, ordinal = 0, require = 0, remap = false)
    private static int nexus$beside(int width) {
        boolean moved = Config.Baked.bodyTemperatureDisplayOffsetX != 0 || Config.Baked.bodyTemperatureDisplayOffsetY != 0;
        return moved ? width : width - 2 * BeltClient.taken(false);
    }
}
