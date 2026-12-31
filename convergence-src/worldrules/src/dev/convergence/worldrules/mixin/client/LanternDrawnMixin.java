package dev.convergence.worldrules.mixin.client;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.vertex.PoseStack;
import dev.convergence.worldrules.client.LanternLight;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

/** The lantern on a hip is drawn as a bare block, of which a shader does not learn that it shines. */
@Pseudo
@Mixin(targets = "toni.immersivelanterns.client.HipLanternLayer", remap = false)
abstract class LanternDrawnMixin {
    @WrapOperation(method = "render(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;ILnet/minecraft/client/player/AbstractClientPlayer;FFFFFF)V", require = 0, remap = false,
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/block/BlockRenderDispatcher;renderSingleBlock(Lnet/minecraft/world/level/block/state/BlockState;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;II)V", remap = false))
    private void worldrules$shines(BlockRenderDispatcher d, BlockState s, PoseStack pose, MultiBufferSource to, int light, int overlay, Operation<Void> draw) {
        int before = LanternLight.drawing(s);
        try { draw.call(d, s, pose, to, light, overlay); } finally { LanternLight.drawn(before); }
    }
}
