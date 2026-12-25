package dev.convergence.shaderfixes.mixin;

import dev.convergence.shaderfixes.LateDraws;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** The mod's stand-ins for a shader pack (sky events, light pillars, rays, rain curtains) are entities; {@link LateDraws} shows them properly. */
@Mixin(targets = "com.enzonic.aeronauticswinds.client.StormSkyRenderer", remap = false)
public abstract class AtmosphericsPackTypeMixin {
    @Inject(method = "packSafeType(Ljava/lang/String;Lnet/minecraft/client/renderer/RenderStateShard$TransparencyStateShard;Lnet/minecraft/resources/ResourceLocation;)Lnet/minecraft/client/renderer/RenderType;",
        at = @At("RETURN"), remap = false)
    private static void shaderfixes$late(String name, @Coerce Object blend, ResourceLocation texture, CallbackInfoReturnable<RenderType> cir) {
        if (texture.getPath().endsWith("veil_coverage.png")) LateDraws.striped(cir.getReturnValue(), name.endsWith("events_sp") ? 1.8F : 1);
        else LateDraws.flat(cir.getReturnValue());
    }
}
