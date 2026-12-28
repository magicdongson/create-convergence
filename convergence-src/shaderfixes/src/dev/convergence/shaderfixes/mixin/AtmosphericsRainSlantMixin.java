package dev.convergence.shaderfixes.mixin;

import com.enzonic.aeronauticswinds.client.RainShape;
import dev.convergence.shaderfixes.RainRoofs;
import net.minecraft.client.multiplayer.ClientLevel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Leaning rain stays out of buildings. gust() is asked once for each column, just before its lean is read. */
@Mixin(value = RainShape.class, remap = false)
abstract class AtmosphericsRainSlantMixin {
    @Inject(method = "begin", at = @At("RETURN"))
    private static void shaderfixes$begin(ClientLevel level, double x, double y, double z, float partial, CallbackInfo ci) { RainRoofs.begin(level, y); }

    @Inject(method = "gust", at = @At("HEAD"))
    private static void shaderfixes$column(int x, int z, CallbackInfoReturnable<Float> ci) { RainRoofs.column(x, z); }
}
