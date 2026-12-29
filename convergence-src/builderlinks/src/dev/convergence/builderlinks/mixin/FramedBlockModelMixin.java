package dev.convergence.builderlinks.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import dev.convergence.builderlinks.PaneCamo;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.model.data.ModelData;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import xfacthd.framedblocks.api.camo.CamoContent;
import xfacthd.framedblocks.client.model.FramedBlockModel;

/** Create's glass joins what is the same block. It was asked as the framed block, and no neighbour looks like one. */
@Mixin(FramedBlockModel.class)
abstract class FramedBlockModelMixin {
    @WrapOperation(method = "getModelData", at = @At(value = "INVOKE", ordinal = 0, target = "Lnet/minecraft/client/resources/model/BakedModel;getModelData(Lnet/minecraft/world/level/BlockAndTintGetter;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;Lnet/neoforged/neoforge/client/model/data/ModelData;)Lnet/neoforged/neoforge/client/model/data/ModelData;"))
    private ModelData links$asGlass(BakedModel camo, BlockAndTintGetter level, BlockPos pos, BlockState state, ModelData data, Operation<ModelData> original, @Local CamoContent<?> content) {
        BlockState look = content.getAppearanceState();
        return original.call(camo, level, pos, PaneCamo.glass(look) ? look : state, data);
    }
}
