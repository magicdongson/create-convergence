package dev.convergence.handfit.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.mojang.blaze3d.vertex.PoseStack;
import dev.convergence.handfit.Sleeves;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.ItemInHandRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import org.spongepowered.asm.mixin.Mixin;

/** While the hands are drawn, the player wears what others see: Punchy shows the chestplate on the arms and knew only the real one. */
@Mixin(ItemInHandRenderer.class)
abstract class HandsMixin {
    @WrapMethod(method = "renderHandsWithItems")
    private void handfit$sleeves(float part, PoseStack pose, MultiBufferSource.BufferSource buffer, LocalPlayer player, int light, Operation<Void> draw) {
        var real = Sleeves.dress(player);
        try { draw.call(part, pose, buffer, player, light); } finally { Sleeves.undress(player, real); }
    }
}
