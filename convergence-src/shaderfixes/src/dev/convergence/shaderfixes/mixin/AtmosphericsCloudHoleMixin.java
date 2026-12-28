package dev.convergence.shaderfixes.mixin;

import com.enzonic.aeronauticswinds.weather.event.RareEvent;
import dev.convergence.shaderfixes.CloudHole;
import net.irisshaders.iris.Iris;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;
import org.joml.Vector3f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** With a shader pack {@link CloudHole} draws the sheet of cloud around a fallstreak hole. The falling ice stays the mod's. */
@Mixin(targets = "com.enzonic.aeronauticswinds.client.VoyageRenderer", remap = false)
public abstract class AtmosphericsCloudHoleMixin {
    @Shadow private static double sheetY() { throw new AssertionError(); }
    @Shadow private static double holeRadius(RareEvent rare, double time) { throw new AssertionError(); }

    @Inject(method = "fallstreakSheet", at = @At("HEAD"), cancellable = true, remap = false)
    private static void shaderfixes$sheet(@Coerce Object draw, RareEvent rare, double time, double strength, float day, CallbackInfo ci) {
        var level = Minecraft.getInstance().level;
        if (level == null || !Iris.isPackInUseQuick()) return;
        ci.cancel();
        float a = level.getSunAngle(1);
        CloudHole.draw(rare.x(time), sheetY(), rare.z(time), rare.headingX(), rare.headingZ(), rare.radius(), holeRadius(rare, time), strength, day,
            new Vector3f(-Mth.sin(a), Mth.cos(a), 0));
    }
}
