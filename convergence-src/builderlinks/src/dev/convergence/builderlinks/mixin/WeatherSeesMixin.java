package dev.convergence.builderlinks.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.convergence.builderlinks.Windows;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Weather Glass looks for glass by the block; framed glass answers with the glass on it. */
@Mixin(targets = {"com.duffopuffo.weatherglass.client.FilmSprites", "com.duffopuffo.weatherglass.client.FogCover", "com.duffopuffo.weatherglass.client.RainExposure"}, remap = false)
abstract class WeatherSeesMixin {
    @WrapOperation(method = "*", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/BlockAndTintGetter;getBlockState(Lnet/minecraft/core/BlockPos;)Lnet/minecraft/world/level/block/state/BlockState;"))
    private static BlockState links$glass(BlockAndTintGetter level, BlockPos pos, Operation<BlockState> original) { return Windows.seen(level, pos, original.call(level, pos)); }
}
