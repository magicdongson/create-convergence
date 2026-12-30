package dev.convergence.shaderfixes.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.convergence.shaderfixes.PackStacks;
import java.util.List;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Diorama asks every resource pack for the texture of every mob near you, again and again. With this many packs and sixty animals that made the frame stutter. */
@Pseudo
@Mixin(targets = "dev.diorama.render.MobFaces", remap = false)
abstract class DioramaFacesMixin {
    @WrapOperation(method = "resolveFallback", require = 0, at = @At(value = "INVOKE", target = "Lnet/minecraft/server/packs/resources/ResourceManager;getResourceStack(Lnet/minecraft/resources/ResourceLocation;)Ljava/util/List;"))
    private static List<Resource> shaderfixes$once(ResourceManager m, ResourceLocation id, Operation<List<Resource>> look) {
        return PackStacks.get(m, id, () -> look.call(m, id));
    }

    @Inject(method = "reload", at = @At("HEAD"), require = 0)
    private static void shaderfixes$forget(ResourceManager m, CallbackInfo ci) { PackStacks.forget(); }
}
