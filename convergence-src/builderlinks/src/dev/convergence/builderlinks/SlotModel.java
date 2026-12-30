package dev.convergence.builderlinks;

import dev.tazer.offgrid.client.ConnectionView;
import java.util.function.Supplier;
import net.fabricmc.fabric.api.renderer.v1.model.FabricBakedModel;
import net.fabricmc.fabric.api.renderer.v1.render.RenderContext;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.model.BakedModelWrapper;
import net.neoforged.neoforge.client.model.data.ModelData;

/** The pane in a slab, for the renderer of the chunk. */
public final class SlotModel extends BakedModelWrapper<BakedModel> implements FabricBakedModel {
    private final SlabPanes.Slot slot;

    public SlotModel(SlabPanes.Slot slot) { super(ThinQuads.model(slot.state())); this.slot = slot; }

    @Override
    public ModelData getModelData(BlockAndTintGetter level, BlockPos pos, BlockState state, ModelData data) {
        var look = ThinQuads.look(level, pos, slot, originalModel.getModelData(ConnectionView.of(level, state, pos), pos, state, ModelData.EMPTY));
        return ModelData.builder().with(ThinQuads.LOOK, look).build();
    }

    @Override
    public net.neoforged.neoforge.client.ChunkRenderTypeSet getRenderTypes(BlockState state, RandomSource rand, ModelData data) {
        var look = data.get(ThinQuads.LOOK);
        return originalModel.getRenderTypes(state, rand, look == null ? data : look.data());
    }

    @Override public boolean isVanillaAdapter() { return false; }

    @Override
    public void emitBlockQuads(BlockAndTintGetter level, BlockState state, BlockPos pos, Supplier<RandomSource> rand, RenderContext ctx) { Glass.emit(slot, this, level, state, pos, rand, ctx); }
}
