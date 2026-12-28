package dev.convergence.nexus.mixin;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.mojang.blaze3d.vertex.PoseStack;
import dev.convergence.nexus.client.OnTheBack;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Each condition is put inside the ones that came before it, so the low priority makes this the outermost: GeckoLib and Iron's Lib draw their own helmets in theirs. */
@Mixin(value = HumanoidArmorLayer.class, priority = 500)
abstract class HelmetUnderHatMixin {
    @WrapWithCondition(method = "render(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;ILnet/minecraft/world/entity/LivingEntity;FFFFFF)V", remap = false,
            at = @At(value = "INVOKE", remap = false, target = "Lnet/minecraft/client/renderer/entity/layers/HumanoidArmorLayer;renderArmorPiece(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/entity/EquipmentSlot;ILnet/minecraft/client/model/HumanoidModel;FFFFFF)V"))
    private boolean nexus$hat(HumanoidArmorLayer<?, ?, ?> layer, PoseStack pose, MultiBufferSource buffer, LivingEntity e, EquipmentSlot slot, int light, HumanoidModel<?> model, float a, float b, float c, float d, float f, float g) {
        return slot != EquipmentSlot.HEAD || !OnTheBack.hat(e);
    }
}
