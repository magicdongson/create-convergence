package dev.convergence.builderlinks.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.convergence.builderlinks.Windows;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Weather Glass looks for glass by the block; framed glass answers with the glass on it. */
@Mixin(targets = {"com.duffopuffo.weatherglass.client.FilmSprites", "com.duffopuffo.weatherglass.client.FogCover", "com.duffopuffo.weatherglass.client.RainExposure"}, remap = false)
abstract class WeatherSeesMixin {
    @WrapOperation(method = "*", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/BlockAndTintGetter;getBlockState(Lnet/minecraft/core/BlockPos;)Lnet/minecraft/world/level/block/state/BlockState;"))
    private static BlockState links$glass(BlockAndTintGetter level, BlockPos pos, Operation<BlockState> original) {
        BlockState here = original.call(level, pos);
        // while a chunk section is drawn only 2 blocks around it can be seen, all beyond is air: every 16 blocks a large window seemed to end
        if (here.isAir() && !(level instanceof Level) && Minecraft.getInstance().level != null) here = original.call(level = Minecraft.getInstance().level, pos);
        return Windows.seen(level, pos, here);
    }
}
