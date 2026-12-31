package dev.convergence.shaderfixes.mixin;

import dev.convergence.shaderfixes.Settings;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** The white balls in snowy land: in Deep Freeze over a hundred soft glows stand around the player, a fiftieth of a block a second.
 *  A second kind of the same dust are small white squares that sink a third of a block a second.
 *  Shader packs draw both solid. Only with {@link Settings#ice()}. */
@Mixin(targets = {"com.enzonic.aeronauticswinds.client.FairWeatherVisuals", "com.enzonic.aeronauticswinds.client.WeatherEventVisuals"}, remap = false)
abstract class AtmosphericsHangingIceMixin {
    @Inject(method = {"diamondDust", "iceGlints"}, at = @At("HEAD"), cancellable = true)
    private static void shaderfixes$ice(CallbackInfo ci) { if (!Settings.ice()) ci.cancel(); }
}
