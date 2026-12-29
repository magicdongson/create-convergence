package dev.convergence.combine.mixin;

import java.util.Map;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

/** A weapon with its own trail but without a "conditional" list, as a data pack may have it, ended the game at the first blow with Better Combat 2.4.0. */
@Mixin(targets = "net.bettercombat.api.fx.ConditionalTrailAppearance", remap = false)
abstract class TrailMixin {
    @ModifyArg(method = "merge", at = @At(value = "INVOKE", target = "Ljava/util/LinkedHashMap;putAll(Ljava/util/Map;)V"), remap = false)
    private Map<String, Object> combine$none(Map<String, Object> conditional) { return conditional == null ? Map.of() : conditional; }
}
