package dev.convergence.nexus.mixin;

import dev.convergence.nexus.client.OnTheBack;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "com.mrcrayfish.backpacked.client.renderer.entity.layers.BackpackLayer", remap = false)
abstract class BackpackUnderTankMixin {
    @Inject(method = "render(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;ILnet/minecraft/world/entity/player/Player;FFFFFF)V", at = @At("HEAD"), cancellable = true, require = 0, remap = false)
    private void nexus$tank(PoseStack pose, MultiBufferSource buffer, int light, Player p, float a, float b, float c, float d, float e, float f, CallbackInfo ci) { if (OnTheBack.tank(p)) ci.cancel(); }
}
