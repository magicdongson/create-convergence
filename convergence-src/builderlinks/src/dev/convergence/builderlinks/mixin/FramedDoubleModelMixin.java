package dev.convergence.builderlinks.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import dev.convergence.builderlinks.ThinQuads;
import net.neoforged.neoforge.client.model.data.ModelData;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import xfacthd.framedblocks.api.block.blockentity.IFramedDoubleBlockEntity;
import xfacthd.framedblocks.client.model.FramedDoubleBlockModel;

/** Faces between the halves are left out when one of them is solid. A pane is never against the other half. */
@Mixin(FramedDoubleBlockModel.class)
abstract class FramedDoubleModelMixin {
    @ModifyExpressionValue(method = "getQuads(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/core/Direction;Lnet/minecraft/util/RandomSource;Lnet/neoforged/neoforge/client/model/data/ModelData;Lnet/minecraft/client/renderer/RenderType;)Ljava/util/List;",
            at = @At(value = "INVOKE", target = "Lxfacthd/framedblocks/client/model/FramedDoubleBlockModel;hasSolidCamo(Lnet/neoforged/neoforge/client/model/data/ModelData;)Z"))
    private boolean links$both(boolean solid, @Local(argsOnly = true) ModelData data) {
        return solid && !thin(data.get(IFramedDoubleBlockEntity.DATA_ONE)) && !thin(data.get(IFramedDoubleBlockEntity.DATA_TWO));
    }

    private static boolean thin(ModelData d) { return d != null && d.has(ThinQuads.LOOK); }
}
