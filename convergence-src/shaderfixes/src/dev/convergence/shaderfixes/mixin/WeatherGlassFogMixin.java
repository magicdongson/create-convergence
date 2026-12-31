package dev.convergence.shaderfixes.mixin;

import com.duffopuffo.weatherglass.client.FogBlurRenderer;
import com.mojang.blaze3d.systems.RenderSystem;
import dev.convergence.shaderfixes.LateDepth;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Weather Glass draws fogged and frosted windows after the shader pack, by the depth the pack left behind. That one is shrunken
 *  (see {@link LateDepth}), so windows showed through the roof above them. */
@Mixin(value = FogBlurRenderer.class, remap = false)
abstract class WeatherGlassFogMixin {
    /** Weather Glass puts the film 5 thousandths of a block, its rim 3, behind the front of the pane. Clear glass leaves no depth there, but
     *  stained and framed glass, and with a shader pack all glass, hid its own film: always without the pack, with it from 3 blocks on. */
    @ModifyArg(method = "fog", at = @At(value = "INVOKE", target = "Lcom/duffopuffo/weatherglass/client/FogBlurRenderer;fogQuad(Lcom/mojang/blaze3d/vertex/BufferBuilder;Lnet/minecraft/core/BlockPos;Lnet/minecraft/core/Direction;FLnet/minecraft/world/phys/Vec3;Lnet/minecraft/client/renderer/texture/TextureAtlasSprite;[I[FFFF)V"), index = 10)
    private static float shaderfixes$before(float behind) { return behind - 0.008F; }  // film 3, rim 5 before the pane

    /** The blur without a shader pack: its mask was 10 thousandths behind the front. */
    @ModifyConstant(method = "maskQuad", constant = {@Constant(floatValue = 0.01F), @Constant(floatValue = -0.01F)})
    private static float shaderfixes$mask(float behind) { return behind * -0.3F; }

    @Inject(method = "fog", at = @At("HEAD"))
    private static void shaderfixes$realDepth(CallbackInfo ci) {
        // far away 3 thousandths are less than a depth can tell apart, and an enlarged one is coarser still
        if (LateDepth.ready()) RenderSystem.polygonOffset(-3, -500); else RenderSystem.polygonOffset(-1, -10);
        RenderSystem.enablePolygonOffset();
    }

    @Inject(method = "fog", at = @At("RETURN"))
    private static void shaderfixes$done(CallbackInfo ci) {
        RenderSystem.polygonOffset(0, 0);
        RenderSystem.disablePolygonOffset();
    }
}
