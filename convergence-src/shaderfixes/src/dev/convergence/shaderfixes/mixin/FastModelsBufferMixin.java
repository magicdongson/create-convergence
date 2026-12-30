package dev.convergence.shaderfixes.mixin;

import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.VertexFormat;
import dev.convergence.shaderfixes.FastModels;
import org.lwjgl.system.MemoryStack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Sodium copies the boxes of a model into a buffer in one piece, but since 0.8.15 only if the buffer has the very same vertex format. With a shader pack Iris makes
 *  the vertices longer, so every mob, item and block entity went in vertex by vertex, although Iris registers a converter for it. Sodium also renamed push, and
 *  Iris' own hook on it, which keeps its count of the corners of a face right, no longer finds it. Both are put back here. */
@Mixin(value = BufferBuilder.class, priority = 1600)
abstract class FastModelsBufferMixin {
    @Shadow @Final private VertexFormat format;
    @Shadow @Final private VertexFormat.Mode mode;
    @Shadow private void endLastVertex() {}
    @Shadow(remap = false) private boolean skipEndVertexOnce; // Iris

    /** Takes the place of the default in Sodium's BufferBuilderExtension. */
    public boolean sodium$canUseIntrinsics(VertexFormat f) {
        return f == format || FastModels.on && mode == VertexFormat.Mode.QUADS && FastModels.converts(f, format);
    }

    @Inject(method = "sodium$push", at = @At("HEAD"), remap = false)
    private void shaderfixes$finishFace(MemoryStack stack, long ptr, int count, VertexFormat f, CallbackInfo ci) {
        if (mode == VertexFormat.Mode.QUADS && FastModels.extended(format)) endLastVertex(); // else the last corner written by hand would be lost
    }

    @Inject(method = "sodium$push", at = @At("TAIL"), remap = false)
    private void shaderfixes$ownFace(MemoryStack stack, long ptr, int count, VertexFormat f, CallbackInfo ci) {
        if (mode == VertexFormat.Mode.QUADS && FastModels.extended(format)) skipEndVertexOnce = true; // what was copied is complete and is not a corner of the next face
    }
}
