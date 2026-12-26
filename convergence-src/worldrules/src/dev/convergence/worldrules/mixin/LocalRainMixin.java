package dev.convergence.worldrules.mixin;

import dev.convergence.worldrules.LocalRain;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Legendary Survival gets players wet and cools them in the rain that they see. It has checked for a roof by this point. */
@Pseudo
@Mixin(targets = "sfiomn.legendarysurvivaloverhaul.util.WorldUtil", remap = false)
public abstract class LocalRainMixin {
    @Inject(method = "getPrecipitationAt", remap = false, cancellable = true, at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/Level;isRaining()Z", remap = false))
    private static void worldrules$local(Level level, Player player, BlockPos pos, CallbackInfoReturnable<Biome.Precipitation> cir) {
        Biome.Precipitation here = LocalRain.at(level, pos);
        if (here != null) cir.setReturnValue(here);
    }
}
