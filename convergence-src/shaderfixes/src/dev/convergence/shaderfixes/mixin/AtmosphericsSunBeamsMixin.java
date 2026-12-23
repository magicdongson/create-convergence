package dev.convergence.shaderfixes.mixin;

import com.enzonic.aeronauticswinds.client.IrisCloudCompat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import dev.convergence.shaderfixes.LateSunBeams;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** With a shader pack in use, {@link LateSunBeams} draws the beams after the pack is done. Without one nothing changes. */
@Mixin(targets = "com.enzonic.aeronauticswinds.client.SunBeams", remap = false)
public abstract class AtmosphericsSunBeamsMixin {
    @Shadow(remap = false)
    static int render(VertexConsumer out, PoseStack.Pose pose, ClientLevel level, Vec3 camera, float partialTick) { throw new AssertionError(); }

    @Inject(method = "render", at = @At("HEAD"), cancellable = true, remap = false)
    private static void shaderfixes$afterThePack(VertexConsumer out, PoseStack.Pose pose, ClientLevel level, Vec3 camera, float partialTick,
                                                 CallbackInfoReturnable<Integer> cir) {
        if (LateSunBeams.drawing() || !IrisCloudCompat.isShaderPackInUse()) return;
        LateSunBeams.hold(late -> render(late, pose, level, camera, partialTick));
        cir.setReturnValue(0);
    }
}
