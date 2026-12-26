package dev.convergence.worldrules.mixin;

import dev.convergence.worldrules.Graves;
import it.hurts.sskirillss.yagm.component.level.GraveStoneLevels;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Every way a gravestone comes to stand ends in finishPlacement. Without room for one, its contents drop. YAGM has an event for this, but never fires it. */
@Pseudo
@Mixin(targets = "it.hurts.sskirillss.yagm.component.placement.GravePlacementService", remap = false)
abstract class GravePlacedMixin {
    @Inject(method = "finishPlacement", remap = false, at = @At("TAIL"))
    private static void worldrules$stands(ServerLevel level, BlockPos pos, CompoundTag grave, GraveStoneLevels tier, UUID owner, String name, ResourceLocation variant, boolean recovery, boolean cemetery, CallbackInfo ci) {
        Graves.landed(level, pos, grave);
    }

    @Inject(method = "dropUnplacedGrave", remap = false, at = @At("HEAD"))
    private static void worldrules$dropped(ServerLevel level, BlockPos pos, CompoundTag grave, CallbackInfo ci) { Graves.landed(level, pos, grave); }
}
