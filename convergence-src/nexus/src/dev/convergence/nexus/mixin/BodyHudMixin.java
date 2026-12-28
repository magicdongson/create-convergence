package dev.convergence.nexus.mixin;

import dev.convergence.nexus.client.BeltClient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import sfiomn.legendarysurvivaloverhaul.config.Config;

/** Legendary Survival Overhaul draws the wounded body right of the hotbar, where the tool slot is. The width only decides where it goes. */
@Pseudo
@Mixin(targets = "sfiomn.legendarysurvivaloverhaul.client.render.RenderBodyDamageGui", remap = false)
abstract class BodyHudMixin {
    @ModifyVariable(method = "drawBodyDamage", at = @At("HEAD"), argsOnly = true, ordinal = 0, require = 0, remap = false)
    private static int nexus$beside(int width) {
        boolean moved = Config.Baked.bodyDamageIndicatorOffsetX != 0 || Config.Baked.bodyDamageIndicatorOffsetY != 0; // placed by the player
        return moved ? width : width + 2 * BeltClient.taken(true);
    }
}
