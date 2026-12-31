package dev.convergence.worldrules.mixin;

import com.leclowndu93150.thaumaturge.content.essentia.reservoir.BlockEntityEssentiaReservoir;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

/** An Essentia Reservoir creaks every 12 to 25 seconds, at full volume. It stays as a hint, at a quarter of that. */
@Mixin(BlockEntityEssentiaReservoir.class)
abstract class ReservoirCreakMixin {
    @ModifyArg(method = "creak", index = 4, at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/Level;playSound(Lnet/minecraft/world/entity/player/Player;Lnet/minecraft/core/BlockPos;Lnet/minecraft/sounds/SoundEvent;Lnet/minecraft/sounds/SoundSource;FF)V"))
    private float worldrules$quieter(float volume) { return volume * .25F; }
}
