package dev.convergence.worldrules.mixin.client;

import dev.convergence.worldrules.client.LanternLight;
import it.unimi.dsi.fastutil.objects.Object2IntFunction;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/** What the shader is told is in the hand; Immersive Lanterns puts the lantern on the belt there. */
@Pseudo
@Mixin(targets = "net.irisshaders.iris.uniforms.IdMapUniforms$HeldItemSupplier", remap = false)
abstract class LanternHeldMixin {
    @Shadow(remap = false) @Final private Object2IntFunction<?> itemIdMap;

    @ModifyVariable(method = "update", at = @At("STORE"), ordinal = 0, require = 0, remap = false)
    private ItemStack worldrules$asOneItKnows(ItemStack held) { return LanternLight.held(held, itemIdMap); }
}
