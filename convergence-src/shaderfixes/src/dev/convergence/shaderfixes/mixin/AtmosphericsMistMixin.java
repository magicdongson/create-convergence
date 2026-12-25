package dev.convergence.shaderfixes.mixin;

import com.enzonic.aeronauticswinds.weather.event.RareEvent;
import dev.convergence.shaderfixes.Mist;
import net.irisshaders.iris.Iris;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.util.Mth;
import org.joml.Vector3f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** With a shader pack {@link Mist} draws the sea of clouds. */
@Mixin(targets = "com.enzonic.aeronauticswinds.client.BiomeEventRenderer", remap = false)
public abstract class AtmosphericsMistMixin {
    @Shadow private static double deckHeight(ClientLevel level, RareEvent event, double time) { throw new AssertionError(); }

    @Inject(method = "cloudSea", at = @At("HEAD"), cancellable = true, remap = false)
    private static void shaderfixes$mist(@Coerce Object draw, ClientLevel level, RareEvent event, double time, float partial, double strength, float day, CallbackInfo ci) {
        if (!Iris.isPackInUseQuick()) return;
        ci.cancel();
        var cam = Minecraft.getInstance().gameRenderer.getMainCamera().getPosition();
        if (Math.hypot(cam.x - event.x(time), cam.z - event.z(time)) > event.radius() + 300) return;
        float a = level.getSunAngle(partial);
        Mist.draw(deckHeight(level, event, time), time, strength, day, new Vector3f(-Mth.sin(a), Mth.cos(a), 0));
    }
}
