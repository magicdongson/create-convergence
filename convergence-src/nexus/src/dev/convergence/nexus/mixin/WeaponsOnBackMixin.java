package dev.convergence.nexus.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.convergence.nexus.client.OnTheBack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Weapon Master hangs hotbar items on the back, where they stuck in the backpack. */
@Pseudo
@Mixin(targets = "com.minecraftserverzone.weaponmaster.itemlayers.HumanoidItemLayer", remap = false)
abstract class WeaponsOnBackMixin {
    @Inject(method = "renderPlayerWithItems", at = @At("HEAD"), require = 0, remap = false)
    private void nexus$who(LivingEntity e, PoseStack pose, MultiBufferSource buffer, int light, CallbackInfo ci) { OnTheBack.wearer(e); }

    @Inject(method = "copyModelPartRotation", at = @At("TAIL"), require = 0, remap = false)
    private void nexus$outside(PoseStack pose, int slot, String[][] at, float a, float b, CallbackInfo ci) { OnTheBack.behindPack(pose, at[slot][1]); }
}
