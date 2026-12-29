package dev.convergence.worldrules.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Whoever climbs a ladder, scaffolding or anything else climbable without a pause gets faster: the usual speed for the first second and a half,
 * then more and more, up to three times after five seconds. A player's own game decides how they move, so this acts there.
 */
@Mixin(LivingEntity.class)
public abstract class LongClimbMixin {
    @Unique private static final int WARM = 30, FULL = 100;
    @Unique private static final double MOST = 3;
    @Unique private int worldrules$climbed;
    @Unique private double worldrules$last;

    /** Once each tick, on the ladder or not. Standing still ends the run; a short gap between two ladders does not. */
    @Inject(method = "handleOnClimbable", at = @At("HEAD"))
    private void worldrules$count(Vec3 v, CallbackInfoReturnable<Vec3> r) {
        if (!((Object) this instanceof Player p)) return;
        double moved = Math.abs(p.getY() - worldrules$last);
        worldrules$last = p.getY();
        if (p.onClimbable() && moved > .05 && moved < 2) worldrules$climbed = Math.min(FULL, worldrules$climbed + 1);
        else worldrules$climbed = Math.max(0, worldrules$climbed - 10);
    }

    @Unique private double worldrules$times() { return 1 + (MOST - 1) * Math.max(0, worldrules$climbed - WARM) / (FULL - WARM); }

    /** Down: the fastest slide. */
    @ModifyArg(method = "handleOnClimbable", at = @At(value = "INVOKE", target = "Ljava/lang/Math;max(DD)D"), index = 1)
    private double worldrules$down(double least) { return least * worldrules$times(); }

    /** Up: after this the game takes 0.08 for gravity and 2% for the air. The last two blocks go at the usual speed, or the player would be thrown over the edge. */
    @ModifyExpressionValue(method = "handleRelativeFrictionAndCalculateMovement", at = @At(value = "CONSTANT", args = "doubleValue=0.2"))
    private double worldrules$up(double speed) {
        if (worldrules$climbed <= WARM || !((Object) this instanceof Player p) || !p.onClimbable()) return speed;
        BlockPos above = p.blockPosition().above(2);
        return p.level().getBlockState(above).isLadder(p.level(), above, p) ? (speed - .08) * worldrules$times() + .08 : speed;
    }
}
