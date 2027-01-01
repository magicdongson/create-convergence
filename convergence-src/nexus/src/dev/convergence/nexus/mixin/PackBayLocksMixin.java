package dev.convergence.nexus.mixin;

import dev.convergence.nexus.client.Chains;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** The locked augment bays of Backpacked's own screen. */
@Pseudo
@Mixin(targets = "com.mrcrayfish.backpacked.client.gui.screen.inventory.BackpackScreen$AugmentIcon", remap = false)
abstract class PackBayLocksMixin {
    @Redirect(method = "draw", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiGraphics;blitSprite(Lnet/minecraft/resources/ResourceLocation;IIII)V"), require = 0, remap = false)
    private void nexus$chains(GuiGraphics g, ResourceLocation sprite, int x, int y, int w, int h) {
        if (sprite.getPath().equals("backpack/lock")) Chains.draw(g, x - 2, y - 2, 1f); else g.blitSprite(sprite, x, y, w, h);
    }
}
