package dev.convergence.tetheredcam.mixin.ship;

import com.github.exopandora.shouldersurfing.config.PlayerConfig;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

/** Without a settings file, too, bodies are solid. With this setting on, Shoulder Surfing fades the player's body as the camera comes near it, and it draws every armor in the world, everybody's and in every view, in the see-through layer.
 *  With it off the body is still left out when the camera is right inside it. */
@Mixin(value = PlayerConfig.class, remap = false)
public abstract class SolidBodyMixin {
    @ModifyArg(method = "<init>", index = 1, at = @At(value = "INVOKE", ordinal = 0, target = "Lnet/neoforged/neoforge/common/ModConfigSpec$Builder;define(Ljava/lang/String;Z)Lnet/neoforged/neoforge/common/ModConfigSpec$BooleanValue;"))
    private boolean tetheredcam$solid(boolean theirs) { return false; }
}
