package dev.convergence.shaderfixes.mixin;

import com.enzonic.aeronauticswinds.client.FarCloudBand;
import dev.convergence.shaderfixes.FarClouds;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** The mod's far clouds, painted for Voxy's land as well: see {@link FarClouds}. */
@Mixin(value = FarCloudBand.class, remap = false)
public abstract class AtmosphericsFarBandMixin {
    @Inject(method = "reach", at = @At("HEAD"), cancellable = true, remap = false)
    private static void shaderfixes$voxy(CallbackInfoReturnable<Double> cir) {
        double reach = FarClouds.reach();
        if (reach >= 0) cir.setReturnValue(reach);
    }
    @ModifyVariable(method = "paint", at = @At("HEAD"), argsOnly = true, ordinal = 1, remap = false)
    private static double shaderfixes$nearer(double clip) { return FarClouds.clip(clip); }
    @Inject(method = "quantised", at = @At("HEAD"), cancellable = true, remap = false)
    private static void shaderfixes$clear(int abgr, Vec3 daylight, float[] fog, double solid, CallbackInfoReturnable<Integer> cir) {
        int c = FarClouds.pack(abgr, daylight, solid);
        if (c >= 0) cir.setReturnValue(c);
    }
}
