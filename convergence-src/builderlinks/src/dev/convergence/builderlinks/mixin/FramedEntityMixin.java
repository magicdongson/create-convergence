package dev.convergence.builderlinks.mixin;

import dev.convergence.builderlinks.Thin;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.client.model.data.ModelData;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import xfacthd.framedblocks.api.block.blockentity.FramedBlockEntity;
import xfacthd.framedblocks.api.camo.CamoContainer;

/** Tells the model that the glass is a pane, and the panes around that they may reach for it now. */
@Mixin(FramedBlockEntity.class)
abstract class FramedEntityMixin {
    @Inject(method = "getModelData(Z)Lnet/neoforged/neoforge/client/model/data/ModelData;", at = @At("RETURN"), cancellable = true)
    private void links$pane(boolean culled, CallbackInfoReturnable<ModelData> cir) {
        var pane = Thin.paneOf(((FramedBlockEntity) (Object) this).getCamo());
        if (pane != null) cir.setReturnValue(cir.getReturnValue().derive().with(Thin.PANE, pane).build());
    }

    @Inject(method = "setCamo(Lxfacthd/framedblocks/api/camo/CamoContainer;Z)V", at = @At("RETURN"))
    private void links$reach(CamoContainer<?, ?> camo, boolean second, CallbackInfo ci) {
        BlockEntity be = (BlockEntity) (Object) this;
        if (be.getLevel() != null) Thin.poke(be.getLevel(), be.getBlockPos());
    }

    @Inject(method = "onLoad", at = @At("RETURN"))
    private void links$loaded(CallbackInfo ci) {
        FramedBlockEntity be = (FramedBlockEntity) (Object) this;
        if (be.getLevel() != null && !be.getLevel().isClientSide && Thin.parts(be) != null) Thin.pokeSoon(be.getLevel(), be.getBlockPos());
    }
}
