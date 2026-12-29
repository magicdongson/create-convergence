package dev.convergence.zebras.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import dev.convergence.zebras.ZebraHorse;
import icy.betterhorses.net.IHorseData;
import icy.betterhorses.net.feature.breed.WildTraits;
import net.minecraft.world.entity.animal.horse.AbstractHorse;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Better Horses knows its three wild breeds by name. A zebra is as wary, as hard to tame and as slow to trust as they are. */
@Mixin(value = WildTraits.class, remap = false)
abstract class WildTraitsMixin {
    @ModifyExpressionValue(method = "wild", at = @At(value = "INVOKE", target = "Licy/betterhorses/net/HorseBreed;isWild()Z"))
    private static boolean zebras$wild(boolean was, @Local(argsOnly = true) AbstractHorse h) { return was || h instanceof ZebraHorse; }

    @ModifyExpressionValue(method = "bondRate", at = @At(value = "INVOKE", target = "Licy/betterhorses/net/HorseBreed;isWild()Z"))
    private static boolean zebras$bond(boolean was, @Local(argsOnly = true) IHorseData h) { return was || h instanceof ZebraHorse; }
}
