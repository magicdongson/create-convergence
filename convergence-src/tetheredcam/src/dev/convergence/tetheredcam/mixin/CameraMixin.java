package dev.convergence.tetheredcam.mixin;

import dev.convergence.tetheredcam.Freecam;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Runs after every other mod and writes the fields itself: Sable tilts and moves what goes through setPosition and setRotation with the ship the player is on. */
@Mixin(Camera.class)
public abstract class CameraMixin {
    @Shadow private Vec3 position;
    @Shadow @Final private BlockPos.MutableBlockPos blockPosition;
    @Shadow @Final private Vector3f forwards;
    @Shadow @Final private Vector3f up;
    @Shadow @Final private Vector3f left;
    @Shadow private float xRot;
    @Shadow private float yRot;
    @Shadow private float roll;
    @Shadow @Final private Quaternionf rotation;
    @Shadow private boolean detached;

    @Inject(method = "setup", at = @At("TAIL"))
    private void tetheredcam$fly(BlockGetter level, Entity entity, boolean detached, boolean reverse, float partialTick, CallbackInfo ci) {
        if (!Freecam.active(entity) || (Object) this != Minecraft.getInstance().gameRenderer.getMainCamera()) return;
        Freecam.frame(partialTick);
        if (!Freecam.active()) return;
        position = Freecam.position();
        blockPosition.set(position.x, position.y, position.z);
        xRot = Freecam.pitch();
        yRot = Freecam.yaw();
        roll = 0;
        rotation.rotationYXZ((float) Math.PI - yRot * ((float) Math.PI / 180F), -xRot * ((float) Math.PI / 180F), 0);
        new Vector3f(0, 0, -1).rotate(rotation, forwards);
        new Vector3f(0, 1, 0).rotate(rotation, up);
        new Vector3f(-1, 0, 0).rotate(rotation, left);
        this.detached = true; // draws the player's own body
    }
}
