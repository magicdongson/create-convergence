package dev.convergence.shaderfixes.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import dev.convergence.shaderfixes.RainRoofs;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** The edge of a shower is drawn as sheets 8 blocks wide that stand on the lower of their two ends, so one with an end outdoors hung in the
 *  room behind the wall. Whoever is under a roof does not get the near ones. */
@Mixin(targets = "com.enzonic.aeronauticswinds.client.RainEdges", remap = false)
abstract class AtmosphericsRainEdgeMixin {
    @Inject(method = {"sheet", "streakSheet"}, at = @At("HEAD"), cancellable = true)
    private static void shaderfixes$indoors(CallbackInfo ci, @Local(argsOnly = true) Vec3 cam, @Local(argsOnly = true, ordinal = 0) double x0, @Local(argsOnly = true, ordinal = 1) double z0,
                                            @Local(argsOnly = true, ordinal = 2) double x1, @Local(argsOnly = true, ordinal = 3) double z1) {
        var level = Minecraft.getInstance().level;
        if (level != null && Math.hypot((x0 + x1) / 2 - cam.x, (z0 + z1) / 2 - cam.z) < 24 && RainRoofs.roof(level, Mth.floor(cam.x), Mth.floor(cam.z)) > cam.y) ci.cancel();
    }
}
