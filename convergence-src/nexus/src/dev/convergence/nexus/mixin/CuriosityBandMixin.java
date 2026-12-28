package dev.convergence.nexus.mixin;

import dev.convergence.nexus.client.OnTheBack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

/** Thaumaturge's band was drawn between the head and the hat layer of the skin, and under the brim of a helmet. */
@Pseudo
@Mixin(targets = "com.leclowndu93150.thaumaturge.compat.curio.client.CuriosityBandCurioRenderer", remap = false)
abstract class CuriosityBandMixin {
    @ModifyConstant(method = "render", constant = @Constant(floatValue = -0.26F), require = 0, remap = false)
    private float nexus$front(float z) { return OnTheBack.on ? -0.29F : z; }
}
