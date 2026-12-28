package dev.convergence.shaderfixes.mixin;

import dev.convergence.shaderfixes.RainRoofs;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.util.Mth;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Drops look for a roof only every second tick, and in a storm they pass a wall and cross four blocks of a room by then. */
@Mixin(targets = "com.enzonic.aeronauticswinds.client.WeatherParticles$RainStreak", remap = false)
abstract class AtmosphericsRainDropMixin extends Particle {
    @Shadow @Final private boolean splashes;

    private AtmosphericsRainDropMixin(ClientLevel level, double x, double y, double z) { super(level, x, y, z); }

    @Shadow private void splash(int ground) {}

    @Inject(method = "tick", at = @At("RETURN"), remap = true)
    private void shaderfixes$everyTick(CallbackInfo ci) {
        if (removed || (age & 1) == 0) return;
        int roof = RainRoofs.roof(level, Mth.floor(x), Mth.floor(z));
        if (y > roof) return;
        if (splashes && y > roof - 1.5) splash(roof);
        remove();
    }
}
