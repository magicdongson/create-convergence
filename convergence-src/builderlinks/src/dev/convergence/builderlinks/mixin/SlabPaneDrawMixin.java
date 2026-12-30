package dev.convergence.builderlinks.mixin;

import dev.convergence.builderlinks.SlabPanes;
import dev.convergence.builderlinks.SlotModel;
import net.caffeinemc.mods.sodium.client.render.chunk.compile.pipeline.BlockRenderer;
import net.caffeinemc.mods.sodium.client.render.frapi.render.AbstractBlockRenderContext;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** After a slab comes the pane that shares its block, as a block of its own. */
@Mixin(BlockRenderer.class)
abstract class SlabPaneDrawMixin extends AbstractBlockRenderContext {
    @Unique private boolean links$inSlab;
    @Shadow public abstract void renderModel(BakedModel model, BlockState state, BlockPos pos, BlockPos origin);

    @Inject(method = "renderModel", at = @At("TAIL"))
    private void links$pane(BakedModel model, BlockState state, BlockPos pos, BlockPos origin, CallbackInfo ci) {
        if (links$inSlab) return;
        var slot = SlabPanes.at(slice, pos);
        if (slot == null) return;
        links$inSlab = true;
        try { renderModel(new SlotModel(slot), slot.state(), pos, origin); } finally { links$inSlab = false; }
    }
}
