package dev.convergence.builderlinks.mixin;

import com.duffopuffo.weatherglass.WeatherGlassConfig;
import com.duffopuffo.weatherglass.client.FilmSprites;
import dev.convergence.builderlinks.CutFace;
import java.util.List;
import net.minecraft.client.Minecraft;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.Coerce;
import com.duffopuffo.weatherglass.client.FogBlurRenderer;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.vertex.BufferBuilder;
import dev.convergence.builderlinks.Films;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** The fog covers a whole pane; a framed one is moved and cut. */
@Mixin(value = FogBlurRenderer.class, remap = false)
abstract class WeatherCutMixin {
    @Shadow @Final private static List<?> RIMS;

    @Inject(method = "fogQuad", at = @At("HEAD"))
    private static void links$fog(BufferBuilder out, BlockPos pos, Direction side, float plane, Vec3 camera, TextureAtlasSprite sprite, int[] light, float[] thick, float u0, float u1, float inset, CallbackInfo ci) { Films.begin(pos, side, camera); }

    @WrapOperation(method = "fogQuad", at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/vertex/BufferBuilder;addVertex(FFFIFFIIFFF)V"))
    private static void links$fogCorner(BufferBuilder out, float x, float y, float z, int color, float u, float v, int overlay, int light, float nx, float ny, float nz, Operation<Void> original, @Local(argsOnly = true) TextureAtlasSprite sprite) {
        u = links$inside(u, sprite.getU0(), sprite.getU1(), sprite.contents().width()); v = links$inside(v, sprite.getV0(), sprite.getV1(), sprite.contents().height());
        if (!Films.corner(x, y, z, color >>> 24, u, v, LightTexture.block(light), LightTexture.sky(light))) original.call(out, x, y, z, color, u, v, overlay, light, nx, ny, nz);
    }

    /** Keeps 1/16 of a texture pixel away from the edge of the sprite. Right on it, a block that ends in the middle of a screen pixel shows a line of the next sprite in the atlas. */
    @Unique private static float links$inside(float at, float from, float to, int pixels) { float middle = (from + to) / 2; return middle + (at - middle) * (1 - 1F / (8 * pixels)); }

    @Inject(method = "fogQuad", at = @At("RETURN"))
    private static void links$fogEnd(BufferBuilder out, BlockPos pos, Direction side, float plane, Vec3 camera, TextureAtlasSprite sprite, int[] light, float[] thick, float u0, float u1, float inset, CallbackInfo ci) { Films.endFog(out, OverlayTexture.NO_OVERLAY); }

    @Inject(method = "maskQuad", at = @At("HEAD"))
    private static void links$mask(BufferBuilder out, BlockPos pos, Direction side, float plane, Vec3 camera, int strength, float[] thick, float u0, float u1, float v0, float v1, CallbackInfo ci) { Films.begin(pos, side, camera); }

    @WrapOperation(method = "maskQuad", at = @At(value = "INVOKE", target = "Lcom/duffopuffo/weatherglass/client/FogBlurRenderer;vertex(Lcom/mojang/blaze3d/vertex/BufferBuilder;FFFI)V"))
    private static void links$maskCorner(BufferBuilder out, float x, float y, float z, int alpha, Operation<Void> original) { if (!Films.corner(x, y, z, alpha)) original.call(out, x, y, z, alpha); }

    @Inject(method = "maskQuad", at = @At("RETURN"))
    private static void links$maskEnd(BufferBuilder out, BlockPos pos, Direction side, float plane, Vec3 camera, int strength, float[] thick, float u0, float u1, float v0, float v1, CallbackInfo ci) { Films.endMask(out); }

    /** A cut pane has a frosted edge also where the window goes on all around it. */
    @WrapOperation(method = "render", at = @At(value = "FIELD", target = "Lcom/duffopuffo/weatherglass/client/FogBlurRenderer$Cached;edges:I", opcode = Opcodes.GETFIELD))
    private static int links$hasEdge(@Coerce Object face, Operation<Integer> original) { return ((CutFace) face).links$cut() ? 15 : original.call(face); }

    @Inject(method = "fog", at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/vertex/BufferBuilder;buildOrThrow()Lcom/mojang/blaze3d/vertex/MeshData;"))
    private static void links$cuts(Minecraft mc, WeatherGlassConfig config, Vec3 camera, CallbackInfo ci, @Local BufferBuilder out) {
        int pixels = FilmSprites.PIXELS[FilmSprites.res(config.snowPixels)];
        for (Object face : RIMS) ((CutFace) face).links$draw(out, camera, pixels);
    }
}
