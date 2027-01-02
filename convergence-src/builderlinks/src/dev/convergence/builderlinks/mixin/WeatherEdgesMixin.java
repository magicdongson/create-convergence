package dev.convergence.builderlinks.mixin;

import com.duffopuffo.weatherglass.client.RainExposure;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.sugar.Local;
import dev.convergence.builderlinks.Windows;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockAndTintGetter;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Frost grows from the borders of a window. Next to a framed shape one can end where Weather Glass only sees more glass. */
@Mixin(value = RainExposure.class, remap = false)
abstract class WeatherEdgesMixin {
    @ModifyReturnValue(method = "windowEdges", at = @At("RETURN"))
    private static int links$ends(int edges, @Local(argsOnly = true) BlockAndTintGetter level, @Local(argsOnly = true) BlockPos pos, @Local(argsOnly = true) Direction side) {
        return edges == 15 ? edges : Windows.ends(level, pos, side, edges);
    }
}
