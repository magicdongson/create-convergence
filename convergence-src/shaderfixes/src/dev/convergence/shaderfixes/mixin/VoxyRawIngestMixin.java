// SPDX-License-Identifier: GPL-3.0-only
package dev.convergence.shaderfixes.mixin;

import dev.convergence.shaderfixes.FarAir;
import me.cortex.voxy.commonImpl.WorldIdentifier;
import net.minecraft.world.level.chunk.DataLayer;
import net.minecraft.world.level.chunk.LevelChunkSection;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** The way by which Voxy World Gen hands over real sections, its own and a server's: {@link FarAir} finds out which ones it left out. */
@Mixin(targets = "me.cortex.voxy.common.world.service.VoxelIngestService", remap = false)
abstract class VoxyRawIngestMixin {
    @Inject(method = "rawIngest(Lme/cortex/voxy/commonImpl/WorldIdentifier;Lnet/minecraft/world/level/chunk/LevelChunkSection;IIILnet/minecraft/world/level/chunk/DataLayer;Lnet/minecraft/world/level/chunk/DataLayer;)Z", at = @At("HEAD"), remap = false)
    private static void shaderfixes$arrived(WorldIdentifier id, LevelChunkSection s, int x, int y, int z, DataLayer b, DataLayer k, CallbackInfoReturnable<Boolean> ci) { FarAir.arrived(id, x, y, z); }
}
