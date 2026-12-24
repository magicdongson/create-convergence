package dev.convergence.shaderfixes.mixin;

import com.mojang.blaze3d.vertex.MeshData;
import dev.convergence.shaderfixes.LateDraws;
import net.minecraft.client.renderer.RenderType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(RenderType.class)
public abstract class LateDrawsMixin {
    @Inject(method = "draw", at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/vertex/BufferUploader;drawWithShader(Lcom/mojang/blaze3d/vertex/MeshData;)V"), cancellable = true)
    private void shaderfixes$afterThePack(MeshData mesh, CallbackInfo ci) {
        RenderType self = (RenderType) (Object) this;
        if (!LateDraws.hold(self, mesh)) return;
        self.clearRenderState();
        ci.cancel();
    }
}
