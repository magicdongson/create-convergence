package dev.convergence.shaderfixes.mixin;

import com.duffopuffo.weatherglass.client.SpriteUpload;
import dev.convergence.shaderfixes.GlCopies;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

/** The texture Weather Glass copies its film from was RGBA8, the block atlas is plain RGBA. NVIDIA copies between the two, AMD's driver
 *  answers "internalFormat mismatch" and copies nothing. Made in the atlas' own format, both sides are the same. */
@Mixin(targets = "com.duffopuffo.weatherglass.client.SpriteUpload$Staging", remap = false)
abstract class CopyWeatherGlassStagingMixin {
    @ModifyArg(method = "<init>", index = 2, at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/platform/GlStateManager;_texImage2D(IIIIIIIILjava/nio/IntBuffer;)V"))
    private int shaderfixes$likeTheAtlas(int target, int level, int internal, int w, int h, int border, int format, int type, java.nio.IntBuffer data) {
        int atlas = GlCopies.format(SpriteUpload.atlas(Minecraft.getInstance()).getId());
        return atlas == 0x1908 || atlas == 0x8058 ? atlas : internal;   // RGBA, RGBA8: both take the bytes as they are
    }
}
