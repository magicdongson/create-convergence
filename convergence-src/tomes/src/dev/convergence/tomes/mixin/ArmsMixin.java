package dev.convergence.tomes.mixin;

import dev.convergence.tomes.client.Books;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** The arm that held the book points at it while it floats. Animations of other mods come after this and win. */
@Mixin(HumanoidModel.class)
abstract class ArmsMixin<T extends LivingEntity> {
    @Shadow @Final public ModelPart rightArm;
    @Shadow @Final public ModelPart leftArm;
    @Shadow @Final public ModelPart head;

    @Inject(method = "setupAnim(Lnet/minecraft/world/entity/LivingEntity;FFFFF)V", at = @At("TAIL"))
    private void tomes$reach(T e, float a, float b, float c, float d, float f, CallbackInfo ci) {
        if (!(e instanceof Player p)) return;
        Books.Book book = Books.of(p);
        if (book == null) return;
        float t = book.lift(Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(true));
        boolean left = (p.getMainArm() == HumanoidArm.LEFT) != book.offhand;
        ModelPart arm = left ? leftArm : rightArm;
        arm.xRot = Mth.lerp(t, arm.xRot, -1.15f + head.xRot * 0.8f);
        arm.yRot = Mth.lerp(t, arm.yRot, head.yRot + (left ? 0.35f : -0.35f));
        arm.zRot = Mth.lerp(t, arm.zRot, 0);
    }
}
