package dev.convergence.nexus.mixin;

import com.sorted.client.HeadlessOpens;
import dev.convergence.nexus.compat.SortedCompat;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.BlockHitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Tells the server right before Sorted clicks a container only to read it. When it stores or fetches items the lids still move. */
@Pseudo
@Mixin(targets = "com.sorted.client.SortedClient", remap = false)
abstract class SortedQuietMixin {
    @Shadow(remap = false) private static boolean nearbyScanning;

    @Inject(method = "openWithEmptyHand(Lnet/minecraft/client/Minecraft;Lnet/minecraft/core/BlockPos;Lcom/sorted/client/HeadlessOpens$Who;Lcom/sorted/client/OpenHand$Choice;Lnet/minecraft/world/phys/BlockHitResult;)Lcom/sorted/client/HeadlessOpens$Open;",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/multiplayer/MultiPlayerGameMode;useItemOn(Lnet/minecraft/client/player/LocalPlayer;Lnet/minecraft/world/InteractionHand;Lnet/minecraft/world/phys/BlockHitResult;)Lnet/minecraft/world/InteractionResult;"),
            require = 0, remap = false)
    private static void nexus$onlyLooks(Minecraft mc, BlockPos pos, HeadlessOpens.Who who, @Coerce Object hand, BlockHitResult sight, CallbackInfoReturnable<?> cir) {
        if (who == HeadlessOpens.Who.AUTO || nearbyScanning) SortedCompat.looks(sight != null ? sight.getBlockPos() : pos);
    }
}
