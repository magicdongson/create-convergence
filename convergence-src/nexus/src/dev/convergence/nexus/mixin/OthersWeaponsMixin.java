package dev.convergence.nexus.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.convergence.nexus.client.OnTheBack;
import net.minecraft.client.model.HumanoidModel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** The same for the other players of a server. */
@Pseudo
@Mixin(targets = "com.minecraftserverzone.weaponmaster.itemlayers.RenderHelper", remap = false)
abstract class OthersWeaponsMixin {
    @Inject(method = "copyModelPartRotation(Lnet/minecraft/client/model/HumanoidModel;Lcom/mojang/blaze3d/vertex/PoseStack;I[[Ljava/lang/String;FF)V", at = @At("TAIL"), require = 0, remap = false)
    private static void nexus$outside(HumanoidModel<?> model, PoseStack pose, int slot, String[][] at, float a, float b, CallbackInfo ci) { OnTheBack.behindPack(pose, at[slot][1]); }

    @Redirect(method = "renderOtherPlayerWithItems", at = @At(value = "CONSTANT", args = "classValue=net/minecraft/world/item/TieredItem"), require = 0, remap = false)
    private static boolean nexus$tool(Object item, Class<?> tiered) { return dev.convergence.nexus.BodyTools.tool(item); }
}
