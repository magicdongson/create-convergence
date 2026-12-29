package dev.convergence.shaderfixes.mixin;

import dev.convergence.shaderfixes.LightShapes;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import net.irisshaders.iris.shaderpack.materialmap.BlockMaterialMapping;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = BlockMaterialMapping.class, remap = false)
abstract class IrisLightShapesMixin {
    @Inject(method = "createBlockStateIdMap", at = @At("RETURN"))
    private static void shaderfixes$shapes(CallbackInfoReturnable<Object2IntMap<BlockState>> cir) { LightShapes.add(cir.getReturnValue()); }
}
