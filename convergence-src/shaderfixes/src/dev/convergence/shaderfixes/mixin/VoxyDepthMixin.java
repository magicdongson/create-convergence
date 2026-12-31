package dev.convergence.shaderfixes.mixin;

import com.mojang.blaze3d.systems.RenderSystem;
import dev.convergence.shaderfixes.RainRoofs;
import org.lwjgl.opengl.GL11;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Voxy counts depth the other way round and leaves the depth test like that, behind the back of the game's own notes. Rain and snow, the next
 *  things drawn, then only showed where something stood in front of them: through walls and ceilings, but not in front of the sky or far land. */
@Pseudo
@Mixin(targets = "me.cortex.voxy.client.core.VoxyRenderSystem", remap = false)
abstract class VoxyDepthMixin {
    @Inject(method = "renderOpaque", at = @At("RETURN"))
    private void shaderfixes$depth(CallbackInfo ci) {
        if (!RainRoofs.on) return;
        RenderSystem.depthFunc(GL11.GL_ALWAYS);  // or the game believes that nothing has to be done
        RenderSystem.depthFunc(GL11.GL_LEQUAL);
    }
}
