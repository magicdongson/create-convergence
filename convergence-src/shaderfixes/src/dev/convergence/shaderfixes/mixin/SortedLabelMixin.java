package dev.convergence.shaderfixes.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import dev.convergence.shaderfixes.LabelLight;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.core.Direction;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** The labels of Sorted on chests glowed in the dark: they were always drawn in full light. Now they take the light of their place. */
@Pseudo
@Mixin(targets = "com.sorted.client.ContainerGlanceRenderer", remap = false)
public abstract class SortedLabelMixin {
    private static final String DRAW = "Lcom/sorted/client/ContainerGlanceRenderer;drawLabel(Lcom/mojang/blaze3d/vertex/PoseStack;Lcom/sorted/client/LabelSink;Ljava/util/List;Lnet/minecraft/network/chat/Component;Lcom/sorted/client/ContainerGlanceRenderer$Look;FF)V";

    // the doubles are, in order: the direction of the face (0 to 2), its distance (3), the middle of the label (4 to 6)
    @Inject(method = "render", at = @At(value = "INVOKE", target = DRAW))
    private static void convergence$light(CallbackInfo ci, @Local(ordinal = 0) Direction dir, @Local(ordinal = 4) double x, @Local(ordinal = 5) double y, @Local(ordinal = 6) double z) {
        LabelLight.now = LabelLight.at(x, y, z, dir);
    }

    @Inject(method = "render", at = @At(value = "INVOKE", target = DRAW, shift = At.Shift.AFTER))
    private static void convergence$done(CallbackInfo ci) { LabelLight.now = LightTexture.FULL_BRIGHT; }
}
