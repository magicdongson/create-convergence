package dev.convergence.tetheredcam.mixin;

import dev.convergence.tetheredcam.Freecam;
import net.minecraft.client.renderer.LevelRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

/** A camera inside a solid block would see an empty world; the game already has the answer for spectators, Sodium too. */
@Mixin(LevelRenderer.class)
public abstract class LevelRendererMixin {
    @ModifyArg(method = "renderLevel", index = 3, at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/renderer/LevelRenderer;setupRender(Lnet/minecraft/client/Camera;Lnet/minecraft/client/renderer/culling/Frustum;ZZ)V"))
    private boolean tetheredcam$insideBlocks(boolean spectator) { return spectator || Freecam.active(); }
}
