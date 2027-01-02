// SPDX-License-Identifier: GPL-3.0-only
package dev.convergence.shaderfixes.mixin;

import com.enzonic.aeronauticswinds.client.PackSafe;
import com.enzonic.aeronauticswinds.weather.event.EclipseGeometry;
import dev.convergence.shaderfixes.SunPicture;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.util.Mth;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** With a shader pack the moon, its way and the corona take their size and shape from the sun that is in the sky, see {@link SunPicture}. */
@Mixin(targets = "com.enzonic.aeronauticswinds.client.SpectacleRenderer", remap = false)
public abstract class AtmosphericsSunSizeMixin {
    @Shadow(remap = false) private static DynamicTexture sunTexture;
    @Shadow(remap = false) private static double paintedOffset;
    @Shadow(remap = false) private static double paintedTotal;
    @Shadow(remap = false) public static volatile int devPaintMap;

    @ModifyConstant(method = "packMoon", constant = @Constant(doubleValue = (double) 0.08456001F), remap = false)
    private static double shaderfixes$sun(double a) { return SunPicture.half(); }
    @ModifyConstant(method = "packMoon", constant = @Constant(floatValue = 1.3F), remap = false)
    private static float shaderfixes$moon(float a) { return (float) SunPicture.MOON; }
    @Redirect(method = "packMoon", at = @At(value = "INVOKE", target = "Lcom/enzonic/aeronauticswinds/weather/event/EclipseGeometry;offset(D)D"), remap = false)
    private static double shaderfixes$way(double phase) { shaderfixes$phase = phase; return SunPicture.way(EclipseGeometry.offset(phase)); }
    @Unique private static double shaderfixes$phase;
    /** In a bright sky only the part of the moon that is in front of the sun is drawn. As soon as the corona shows around it, all of it is: there was a light gap between the two. */
    @Redirect(method = "packMoon", at = @At(value = "INVOKE", target = "Lnet/minecraft/util/Mth;lerp(FFF)F", ordinal = 0), remap = false)
    private static float shaderfixes$edge(float total, float sun, float all) {
        double corona = EclipseGeometry.totality(shaderfixes$phase) + .35 * EclipseGeometry.diamondRing(shaderfixes$phase);
        return Mth.lerp((float) Math.min(1, corona * 4), sun / 1.06F * 1.015F, all);
    }
    /** How wide the moon is at this height. */
    @Redirect(method = "packMoon", at = @At(value = "INVOKE", target = "Ljava/lang/Math;sqrt(D)D"), remap = false)
    private static double shaderfixes$square(double wide) { return SunPicture.squareInSky() ? SunPicture.MOON * SunPicture.half() * 100 : Math.sqrt(wide); }

    @Redirect(method = "corona", at = @At(value = "INVOKE", target = "Lcom/enzonic/aeronauticswinds/weather/event/EclipseGeometry;offset(D)D"), remap = false)
    private static double shaderfixes$coronaWay(double phase) { double o = EclipseGeometry.offset(phase); return PackSafe.pack() ? SunPicture.way(o) * SunPicture.inSky() / .07875 : o; }
    /** The corona begins at 0.28 of its size. */
    @ModifyConstant(method = "corona", constant = @Constant(floatValue = 36.5625F), remap = false)
    private static float shaderfixes$corona(float a) { return PackSafe.pack() ? (float) (SunPicture.MOON * SunPicture.inSky() * 100 / .28 * (SunPicture.squareInSky() ? 1.15 : 1)) : a; }

    @Inject(method = "paintSun", at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/platform/NativeImage;setPixelRGBA(III)V"), cancellable = true, remap = false)
    private static void shaderfixes$paint(double offset, double total, CallbackInfo ci) {
        int m = devPaintMap;
        SunPicture.paint(sunTexture.getPixels(), offset, total, (m & 1) != 0 ? -1 : 1, (m & 2) != 0 ? -1 : 1, (m & 4) != 0);
        sunTexture.upload(); ci.cancel();
    }
}
