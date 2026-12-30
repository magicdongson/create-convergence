package dev.convergence.nexus.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import dev.convergence.nexus.client.HudCards;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

/** Diorama puts the effect icons beside its map, in one row that grows towards the middle and has no setting. Here the row goes on below before it runs into the block information or a boss bar. */
@Pseudo
@Mixin(targets = "dev.diorama.MinimapHud", remap = false)
abstract class EffectRowsMixin {
    @Shadow(remap = false) private static int[] covered;
    @Shadow(remap = false) private static int lastBossBars;
    @Shadow(remap = false) @Final private static int[] effectShift;

    @ModifyReturnValue(method = "effectIconX", at = @At("RETURN"), require = 0, remap = false)
    private static int nexus$x(int moved, int x) { return HudCards.effectX(moved, x, effectShift[1], covered, lastBossBars); }

    @ModifyReturnValue(method = "effectIconY", at = @At("RETURN"), require = 0, remap = false)
    private static int nexus$y(int y) { return HudCards.effectY(y); }
}
