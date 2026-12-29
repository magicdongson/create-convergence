package dev.convergence.builderlinks.mixin;

import dev.convergence.builderlinks.Thin;
import net.neoforged.neoforge.client.model.data.ModelData;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import xfacthd.framedblocks.api.block.blockentity.IFramedDoubleBlockEntity;
import xfacthd.framedblocks.common.blockentity.doubled.FramedDoubleBlockEntity;

@Mixin(FramedDoubleBlockEntity.class)
abstract class FramedDoubleEntityMixin {
    @Inject(method = "getModelData(Z)Lnet/neoforged/neoforge/client/model/data/ModelData;", at = @At("RETURN"), cancellable = true)
    private void links$pane(boolean culled, CallbackInfoReturnable<ModelData> cir) {
        var pane = Thin.paneOf(((IFramedDoubleBlockEntity) this).getCamoTwo());
        ModelData all = cir.getReturnValue(), two = all.get(IFramedDoubleBlockEntity.DATA_TWO);
        if (pane != null && two != null) cir.setReturnValue(all.derive().with(IFramedDoubleBlockEntity.DATA_TWO, two.derive().with(Thin.PANE, pane).build()).build());
    }
}
