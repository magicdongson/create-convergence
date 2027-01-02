package dev.convergence.builderlinks.mixin;

import com.duffopuffo.weatherglass.client.FogBlur;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.vertex.BufferBuilder;
import dev.convergence.builderlinks.CutFace;
import dev.convergence.builderlinks.Films;
import dev.convergence.builderlinks.Windows;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** One fogged face, measured when it is first seen. */
@Mixin(targets = "com.duffopuffo.weatherglass.client.FogBlurRenderer$Cached", remap = false)
abstract class WeatherShapeMixin implements CutFace {
    @Shadow @Final private FogBlur.Face face;
    @Shadow @Final private int[] light;
    @Shadow @Final private int variant;
    @Unique private Films.Cuts links$cuts;

    @Override public boolean links$cut() { return links$cuts != null; }
    @Override public void links$draw(BufferBuilder out, Vec3 camera, int pixels) { if (links$cuts != null) Films.drawCuts(out, links$cuts, face.pos(), face.side(), camera, light, variant, pixels, OverlayTexture.NO_OVERLAY); }

    @Inject(method = "<init>", at = @At("RETURN"))
    private void links$findCuts(ClientLevel level, FogBlur.Face face, CallbackInfo ci) { links$cuts = Films.cuts(level, face.pos(), face.side()); }

    @WrapOperation(method = "<init>", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/multiplayer/ClientLevel;getBlockState(Lnet/minecraft/core/BlockPos;)Lnet/minecraft/world/level/block/state/BlockState;"))
    private BlockState links$glass(ClientLevel level, BlockPos pos, Operation<BlockState> original) { return Windows.seen(level, pos, original.call(level, pos)); }
}
