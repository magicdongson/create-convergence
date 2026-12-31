package dev.convergence.combine.mixin;

import com.nukateam.ntgl.common.util.world.ProjectileExplosion;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** Rockets and grenades of the gun library. The client is told that no block breaks, since the server does that, and then took every blast for one
 *  that is too weak for the big picture: a rocket of radius 4 went off as a single small puff. Only the radius decides now, with fire and smoke. */
@Mixin(value = ProjectileExplosion.class, remap = false)
public class NtglBlastMixin {
    @Shadow @Final private float radius;

    @Redirect(method = "finalizeExplosion", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/Level;addParticle(Lnet/minecraft/core/particles/ParticleOptions;DDDDDD)V"))
    private void combine$picture(Level level, ParticleOptions was, double x, double y, double z, double a, double b, double c) {
        if (!level.isClientSide || radius < 2) { level.addParticle(was, x, y, z, a, b, c); return; }
        level.addParticle(ParticleTypes.EXPLOSION_EMITTER, true, x, y, z, 1, 0, 0);
        RandomSource r = level.random;
        double wide = Math.min(6, radius);
        for (int i = 0; i < 7 * wide; i++) {
            double u = r.nextGaussian(), v = Math.abs(r.nextGaussian()) * 0.8, w = r.nextGaussian(), far = 0.03 * wide;
            level.addParticle(i % 3 == 0 ? ParticleTypes.LARGE_SMOKE : ParticleTypes.FLAME, true, x + u * 0.3, y + v * 0.3, z + w * 0.3, u * far, v * far, w * far);
        }
        for (int i = 0; i < wide; i++) level.addParticle(ParticleTypes.LAVA, true, x + r.nextGaussian() * 0.4, y + 0.2, z + r.nextGaussian() * 0.4, 0, 0, 0);
        for (int i = 0; i < wide; i++) level.addParticle(ParticleTypes.CAMPFIRE_COSY_SMOKE, true, x + r.nextGaussian() * wide * 0.25, y + r.nextDouble(), z + r.nextGaussian() * wide * 0.25, 0, 0.05 + r.nextDouble() * 0.05, 0);
    }
}
