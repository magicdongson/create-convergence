package dev.convergence.throwbackfit.mixin;

import com.craisinlord.fightclub.client.CombatModels;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.mcreator.throwback.init.ThrowbackModItems;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Fight Club handles a spear as a flat picture, point up and left. The Blood Gold Spear is a solid model, 22 long, that lies along the other two axes.
 *  In the air and in the own hand before a throw it is drawn without any display settings: turned and moved here so that its point leads.
 *  In the hand that others see it is turned end over end, half around Z, where this model needs half around X: half around Y on top is just that, whichever comes first. */
@Mixin(ItemRenderer.class)
abstract class SpearLookMixin {
    @Inject(method = "render", at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/vertex/PoseStack;translate(FFF)V", ordinal = 0))
    private void throwbackfit$turn(ItemStack s, ItemDisplayContext where, boolean left, PoseStack pose, MultiBufferSource buffers, int light, int overlay, BakedModel model, CallbackInfo ci) {
        if (!s.is(ThrowbackModItems.BLOOD_GOLD_SPEAR.get())) return;
        if (where == ItemDisplayContext.NONE) {
            pose.mulPose(Axis.YP.rotationDegrees(-90));
            pose.scale(16 / 22F, 16 / 22F, 16 / 22F);
            pose.translate(6.5F / 16, -3F / 16, -3F / 16);  // its middle is at 1.5, 11, 11 and not at 8, 8, 8
        } else if (CombatModels.modelSpin() == 180) pose.mulPose(Axis.YP.rotationDegrees(180));
    }
}
