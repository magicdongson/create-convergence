package dev.convergence.combine.mixin;

import com.nukateam.ntgl.common.util.world.ExplosionUtils;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

/** A rocket flies much further than 64 blocks, and beyond that nobody was told that it went off. */
@Mixin(value = ExplosionUtils.class, remap = false)
public class NtglBlastRangeMixin {
    @ModifyConstant(method = "createExplosion", constant = @Constant(doubleValue = 4096.0))
    private static double combine$far(double was) { return 192 * 192; }
}
