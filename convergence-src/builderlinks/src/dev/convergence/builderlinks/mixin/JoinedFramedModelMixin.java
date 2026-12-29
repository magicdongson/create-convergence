package dev.convergence.builderlinks.mixin;

import dev.convergence.builderlinks.Glass;
import java.util.function.Supplier;
import net.fabricmc.fabric.api.renderer.v1.model.FabricBakedModel;
import net.fabricmc.fabric.api.renderer.v1.render.RenderContext;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import xfacthd.framedblocks.api.model.AbstractFramedBlockModel;

@Mixin(AbstractFramedBlockModel.class)
abstract class JoinedFramedModelMixin implements FabricBakedModel {
    @Override public boolean isVanillaAdapter() { return false; }

    @Override
    public void emitBlockQuads(BlockAndTintGetter level, BlockState state, BlockPos pos, Supplier<RandomSource> rand, RenderContext ctx) {
        Glass.emit((BakedModel) this, level, state, pos, rand, ctx, state, ctx.getModelData());
    }
}
