package dev.convergence.shaderfixes.mixin;

import dev.convergence.shaderfixes.PackEclipse;
import dev.convergence.shaderfixes.PackWeather;
import net.irisshaders.iris.gl.uniform.UniformHolder;
import net.irisshaders.iris.gl.uniform.UniformUpdateFrequency;
import net.irisshaders.iris.uniforms.IrisExclusiveUniforms;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = IrisExclusiveUniforms.class, remap = false)
public abstract class IrisEclipseUniformMixin {
    @Inject(method = "addIrisExclusiveUniforms", at = @At("TAIL"), remap = false)
    private static void shaderfixes$eclipse(UniformHolder uniforms, CallbackInfo ci) {
        uniforms.uniform4f(UniformUpdateFrequency.PER_FRAME, "convergenceEclipse", PackEclipse::uniform);
        uniforms.uniform4f(UniformUpdateFrequency.PER_FRAME, "convergenceSun", PackEclipse::sun);
        uniforms.uniform4f(UniformUpdateFrequency.PER_FRAME, "convergenceHaze", PackWeather::haze);
        uniforms.uniform4f(UniformUpdateFrequency.PER_FRAME, "convergenceAir", PackWeather::air);
        uniforms.uniform1f(UniformUpdateFrequency.PER_FRAME, "convergenceNight", PackWeather::night);
    }
}
