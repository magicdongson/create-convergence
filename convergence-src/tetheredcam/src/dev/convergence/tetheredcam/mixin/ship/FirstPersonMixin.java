package dev.convergence.tetheredcam.mixin.ship;

import com.github.exopandora.shouldersurfing.api.client.Perspective;
import com.github.exopandora.shouldersurfing.config.PerspectiveConfig;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Without a settings file, too, the game starts in first person. What the player chooses with F5 is written there and kept. */
@Mixin(value = PerspectiveConfig.class, remap = false)
public abstract class FirstPersonMixin {
    @ModifyExpressionValue(method = "<init>", at = @At(value = "FIELD", target = "Lcom/github/exopandora/shouldersurfing/api/client/Perspective;SHOULDER_SURFING:Lcom/github/exopandora/shouldersurfing/api/client/Perspective;"))
    private Perspective tetheredcam$first(Perspective theirs) { return Perspective.FIRST_PERSON; }
}
