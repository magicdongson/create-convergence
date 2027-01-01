package dev.convergence.nexus.mixin;

import dev.convergence.nexus.client.Chains;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Backpacked's own screen shows the same chains as Nexus. Its lock breaks when the server says so, as before; only the pieces are ours. */
@Pseudo
@Mixin(targets = "com.mrcrayfish.backpacked.client.gui.screen.inventory.UnlockableContainerScreen", remap = false)
abstract class PackLocksMixin {
    @Redirect(method = "renderBackground", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiGraphics;blitSprite(Lnet/minecraft/resources/ResourceLocation;IIII)V"), require = 0, remap = false)
    private void nexus$chains(GuiGraphics g, ResourceLocation sprite, int x, int y, int w, int h) {
        if (sprite.getPath().startsWith("backpack/lock")) Chains.draw(g, x - (16 - w) / 2, y - (16 - h) / 2, 1f); else g.blitSprite(sprite, x, y, w, h);
    }

    @Inject(method = "spawnSlotUnlockedParticles", at = @At("HEAD"), cancellable = true, require = 0, remap = false)
    private void nexus$fall(int x, int y, CallbackInfo ci) {
        Chains.fall(x, y);
        // the shower of experience that can be switched on in its config stays
        if (!com.mrcrayfish.backpacked.Config.CLIENT.glitterBomb.get()) ci.cancel();
    }

    @Inject(method = "renderForeground", at = @At("TAIL"), require = 0, remap = false)
    private void nexus$falls(GuiGraphics g, int mx, int my, float partial, CallbackInfo ci) { Chains.drawFalls(g); }
}
