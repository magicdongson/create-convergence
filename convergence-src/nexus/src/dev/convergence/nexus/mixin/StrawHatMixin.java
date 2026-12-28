package dev.convergence.nexus.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import dev.convergence.nexus.client.OnTheBack;
import net.minecraft.client.model.geom.ModelPart;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** The hat is drawn 1.275 times as big, and so was the way the head moves: a sneaking head sank 4.2 pixels, its hat 5.4, and the hair came out at the top. */
@Pseudo
@Mixin(targets = "com.github.ysbbbbbb.kaleidoscopecookery.client.model.StrawHatModel", remap = false)
abstract class StrawHatMixin {
    @Shadow(remap = false) public abstract ModelPart getHead();

    @Inject(method = "renderToBuffer", at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/vertex/PoseStack;scale(FFF)V", remap = false), require = 0, remap = false)
    private void nexus$follow(PoseStack pose, VertexConsumer to, int light, int overlay, int color, CallbackInfo ci) {
        if (!OnTheBack.on) return;
        ModelPart h = getHead();
        float back = (1 - 1.275f) / 16;
        pose.translate(h.x * back, h.y * back, h.z * back);
    }
}
