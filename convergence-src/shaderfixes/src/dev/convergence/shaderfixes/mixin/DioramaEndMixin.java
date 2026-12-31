package dev.convergence.shaderfixes.mixin;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.levelgen.Heightmap;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Diorama takes a place without light of the sky for a cave. The End has no such light anywhere, so its map always showed caves, on which far land is never drawn. There the ground above the head decides. */
@Pseudo
@Mixin(targets = "dev.diorama.MapSession", remap = false)
abstract class DioramaEndMixin {
    @Shadow @Final private ClientLevel level;
    @Shadow private boolean underground;

    @Inject(method = "updateUnderground", at = @At("HEAD"), cancellable = true, require = 0)
    private void convergence$openWithoutSkyLight(Entity e, CallbackInfo ci) {
        var type = level.dimensionType();
        if (type.hasSkyLight() || type.hasCeiling()) return;
        // like Diorama's own two limits for light: goes in deeper than it comes out
        underground = level.getHeight(Heightmap.Types.MOTION_BLOCKING, e.getBlockX(), e.getBlockZ()) - e.getEyeY() > (underground ? 4 : 8);
        ci.cancel();
    }
}
