package dev.convergence.shaderfixes.mixin;

import dev.convergence.shaderfixes.LateDraws;
import dev.convergence.shaderfixes.PackEclipse;
import org.joml.Vector3f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Our pack draws the eclipse, see {@link PackEclipse}: the mod's own moon, corona and sun picture stay away then. */
@Mixin(targets = "com.enzonic.aeronauticswinds.client.SpectacleRenderer", remap = false)
public abstract class AtmosphericsEclipseMixin {
    @Inject(method = "phase", at = @At("RETURN"), remap = false)
    private static void shaderfixes$phase(CallbackInfoReturnable<Double> cir) { PackEclipse.phase = cir.getReturnValueD(); }

    @Inject(method = {"packMoon", "eclipseLayer", "corona"}, at = @At("HEAD"), cancellable = true, remap = false)
    private static void shaderfixes$byThePack(CallbackInfo ci) { if (PackEclipse.drawn()) ci.cancel(); }

    /** Other packs light the moon before the sun like a solid thing, and it came out grey: drawn dark once their picture is finished. */
    @Redirect(method = "packMoon", at = @At(value = "INVOKE", target = "Lcom/enzonic/aeronauticswinds/client/RareEventRenderer$Draw;skyQuad(Lorg/joml/Vector3f;Lorg/joml/Vector3f;Lorg/joml/Vector3f;Lorg/joml/Vector3f;FFFF)V"), remap = false)
    private static void shaderfixes$dark(@org.spongepowered.asm.mixin.injection.Coerce Object draw, Vector3f a, Vector3f b, Vector3f c, Vector3f d, float red, float green, float blue, float show) { LateDraws.moon(a, b, c, d, red, green, blue, show); }

    /** The mod's own cloud map took the moon away, but these packs draw other clouds, and the ring of light stayed: a ring around a bright sun. */
    @Redirect(method = "packMoon", at = @At(value = "INVOKE", target = "Lcom/enzonic/aeronauticswinds/client/SpectacleRenderer;cloudedOver(Lnet/minecraft/client/multiplayer/ClientLevel;Lnet/minecraft/world/phys/Vec3;Lorg/joml/Vector3f;)Z"), remap = false)
    private static boolean shaderfixes$withItsRing(net.minecraft.client.multiplayer.ClientLevel level, net.minecraft.world.phys.Vec3 cam, Vector3f sun) { return false; }

    @Inject(method = "packRoundSun", at = @At("HEAD"), cancellable = true, remap = false)
    private static void shaderfixes$packsSun(CallbackInfoReturnable<Boolean> cir) { if (PackEclipse.drawn()) cir.setReturnValue(false); }
}
