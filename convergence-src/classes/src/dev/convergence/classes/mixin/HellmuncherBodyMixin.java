package dev.convergence.classes.mixin;

import dev.convergence.classes.Bosses;
import net.mcreator.throwback.procedures.HellmuncherBodyOnEntityTickUpdateProcedure;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.LevelAccessor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Each of the 15 segments looked at every entity within 500 blocks twice a tick to find the one before it. Now it asks the world for it. */
@Mixin(HellmuncherBodyOnEntityTickUpdateProcedure.class)
abstract class HellmuncherBodyMixin {
    @Inject(method = "execute", at = @At("HEAD"), cancellable = true)
    private static void classes$follow(LevelAccessor world, double x, double y, double z, Entity body, CallbackInfo ci) {
        if (body instanceof LivingEntity l) Bosses.follow(l);
        ci.cancel();
    }
}
