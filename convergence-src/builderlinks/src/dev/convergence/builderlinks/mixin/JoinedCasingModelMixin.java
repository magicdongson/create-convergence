package dev.convergence.builderlinks.mixin;

import com.kruf.createcopycatcasing.client.CopycatEncasedModel;
import com.kruf.createcopycatcasing.client.CopycatModelProperties;
import dev.convergence.builderlinks.Frames;
import dev.convergence.builderlinks.Glass;
import java.util.function.Supplier;
import net.fabricmc.fabric.api.renderer.v1.model.FabricBakedModel;
import net.fabricmc.fabric.api.renderer.v1.render.RenderContext;
import net.fabricmc.fabric.impl.renderer.VanillaModelEncoder;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(CopycatEncasedModel.class)
abstract class JoinedCasingModelMixin implements FabricBakedModel {
    @Override public boolean isVanillaAdapter() { return false; }

    @Override
    public void emitBlockQuads(BlockAndTintGetter level, BlockState state, BlockPos pos, Supplier<RandomSource> rand, RenderContext ctx) {
        BlockState look = ctx.getModelData().get(CopycatModelProperties.MATERIAL);
        if (Frames.framed(look)) Glass.emit((BakedModel) this, level, state, pos, rand, ctx, look, ctx.getModelData().get(CopycatModelProperties.WRAPPED_DATA));
        else VanillaModelEncoder.emitBlockQuads((BakedModel) this, state, rand, ctx);
    }
}
