package dev.convergence.shaderfixes.mixin;

import dev.convergence.shaderfixes.Rooms;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleEngine;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** No weather in rooms, see {@link Rooms}. */
@Mixin(ParticleEngine.class)
abstract class RoomParticlesMixin {
    @Shadow protected ClientLevel level;

    @Inject(method = "add", at = @At("HEAD"), cancellable = true)
    private void shaderfixes$outdoors(Particle p, CallbackInfo ci) { if (Rooms.refuses(level, p)) ci.cancel(); }

    @Inject(method = "tickParticle", at = @At("TAIL"))
    private void shaderfixes$blownIn(Particle p, CallbackInfo ci) { if (p.isAlive() && Rooms.refuses(level, p)) p.remove(); }
}
