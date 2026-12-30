package dev.convergence.builderlinks.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.convergence.builderlinks.Windows;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** One fogged face, measured when it is first seen. */
@Mixin(targets = "com.duffopuffo.weatherglass.client.FogBlurRenderer$Cached", remap = false)
abstract class WeatherShapeMixin {
    @WrapOperation(method = "<init>", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/multiplayer/ClientLevel;getBlockState(Lnet/minecraft/core/BlockPos;)Lnet/minecraft/world/level/block/state/BlockState;"))
    private BlockState links$glass(ClientLevel level, BlockPos pos, Operation<BlockState> original) { return Windows.seen(level, pos, original.call(level, pos)); }
}
