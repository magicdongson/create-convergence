package dev.convergence.builderlinks.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.convergence.builderlinks.Windows;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** The same as {@link WeatherSeesMixin}, for the parts that ask the player's world. */
@Mixin(targets = {"com.duffopuffo.weatherglass.client.DustBrush", "com.duffopuffo.weatherglass.client.FogBlur", "com.duffopuffo.weatherglass.client.FogRuns", "com.duffopuffo.weatherglass.client.PlainGlass"}, remap = false)
abstract class WeatherLooksMixin {
    @WrapOperation(method = "*", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/multiplayer/ClientLevel;getBlockState(Lnet/minecraft/core/BlockPos;)Lnet/minecraft/world/level/block/state/BlockState;"))
    private static BlockState links$glass(ClientLevel level, BlockPos pos, Operation<BlockState> original) { return Windows.seen(level, pos, original.call(level, pos)); }
}
