package dev.convergence.shaderfixes.mixin;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.mojang.blaze3d.vertex.VertexConsumer;
import dev.convergence.shaderfixes.Rooms;
import net.minecraft.client.Camera;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleEngine;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** A drop or flake right in front of the eye was a white blot as large as a hand. */
@Mixin(ParticleEngine.class)
abstract class NearDropsMixin {
    @WrapWithCondition(method = "render(Lnet/minecraft/client/renderer/LightTexture;Lnet/minecraft/client/Camera;FLnet/minecraft/client/renderer/culling/Frustum;Ljava/util/function/Predicate;)V",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/client/particle/Particle;render(Lcom/mojang/blaze3d/vertex/VertexConsumer;Lnet/minecraft/client/Camera;F)V"))
    private boolean shaderfixes$near(Particle p, VertexConsumer to, Camera camera, float part) { return !Rooms.weather(p) || p.getBoundingBox().getCenter().distanceToSqr(camera.getPosition()) > 6.25; }
}
