package dev.convergence.worldrules.mixin.client;

import dev.convergence.worldrules.client.LanternLight;
import java.util.Map;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Pseudo
@Mixin(targets = "com.leclowndu93150.thaumaturge.client.lighting.NitorDynamicLights", remap = false)
abstract class LanternLightMixin {
    @ModifyArg(method = "onClientTick", index = 1, require = 0, remap = false,
            at = @At(value = "INVOKE", target = "Lcom/leclowndu93150/thaumaturge/client/lighting/NitorDynamicLights;updateSources(Lnet/minecraft/world/level/lighting/LayerLightEventListener;Ljava/util/Map;)V", remap = false))
    private static Map<Long, Integer> worldrules$lanterns(Map<Long, Integer> at) { return LanternLight.add(at); }
}
