package dev.convergence.builderlinks.mixin;

import com.kruf.createcopycatcasing.client.CopycatEncasedModel;
import com.kruf.createcopycatcasing.client.CopycatModelProperties;
import com.kruf.createcopycatcasing.copycat.CopycatMaterial;
import com.kruf.createcopycatcasing.copycat.ICopycatEncasedBlock;
import dev.convergence.builderlinks.ClientLinks;
import dev.convergence.builderlinks.Framed;
import dev.convergence.builderlinks.Frames;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.ChunkRenderTypeSet;
import net.neoforged.neoforge.client.model.data.ModelData;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** The casing paints a whole block with the look of another. A framed shape is no whole block, so its own model is drawn instead. */
@Mixin(CopycatEncasedModel.class)
abstract class CopycatEncasedModelMixin {
    @Shadow @Final private static ChunkRenderTypeSet OWN_LAYERS;
    @Shadow private static void addInnerQuads(List<BakedQuad> out, BlockState state, Direction side, RandomSource rand, ModelData data) { throw new AssertionError(); }

    @Inject(method = "gatherModelData", at = @At("HEAD"), cancellable = true)
    private void links$gather(ModelData.Builder builder, BlockAndTintGetter level, BlockPos pos, BlockState state, ModelData own, CallbackInfoReturnable<ModelData.Builder> cir) {
        BlockState look = own.get(CopycatModelProperties.MATERIAL);
        ModelData frame = own.get(ClientLinks.FRAME);
        CopycatMaterial m = ICopycatEncasedBlock.copycatAt(level, pos);
        if (look == null && m != null) look = m.get();
        if (!Frames.framed(look)) return;
        var be = m == null ? null : ((Framed) m).links$frame();
        if (frame == null) frame = be == null ? ModelData.EMPTY : be.getModelData(false);
        var shaper = Minecraft.getInstance().getBlockRenderer();
        BlockState inner = state.getBlock() instanceof ICopycatEncasedBlock b ? b.getInnerRenderState(state) : null;
        if (inner != null) builder.with(CopycatModelProperties.INNER_DATA, shaper.getBlockModel(inner).getModelData(level, pos, inner, ModelData.EMPTY));
        int covered = 0;
        if (be != null) for (Direction d : Direction.values()) {
            BlockState mine = Frames.appearance(be, state, d);
            if (mine == state) continue;
            BlockPos n = pos.relative(d);
            BlockState theirs = level.getBlockState(n).getAppearance(level, n, d.getOpposite(), state, pos);
            if (theirs != null && mine.skipRendering(theirs, d)) covered |= 1 << d.ordinal();
        }
        cir.setReturnValue(builder.with(CopycatModelProperties.MATERIAL, look).with(ClientLinks.COVERED, covered)
                .with(CopycatModelProperties.WRAPPED_DATA, shaper.getBlockModel(look).getModelData(level, pos, look, frame)));
    }

    @Inject(method = "getQuads", at = @At("HEAD"), cancellable = true)
    private void links$quads(BlockState state, Direction side, RandomSource rand, ModelData data, RenderType layer, CallbackInfoReturnable<List<BakedQuad>> cir) {
        BlockState look = data.get(CopycatModelProperties.MATERIAL);
        if (!Frames.framed(look)) return;
        ModelData wrapped = data.get(CopycatModelProperties.WRAPPED_DATA);
        if (wrapped == null) wrapped = ModelData.EMPTY;
        BakedModel model = Minecraft.getInstance().getBlockRenderer().getBlockModel(look);
        Integer covered = data.get(ClientLinks.COVERED);
        List<BakedQuad> out = new ArrayList<>();
        if ((side == null || covered == null || (covered & 1 << side.ordinal()) == 0) && (layer == null || model.getRenderTypes(look, rand, wrapped).contains(layer)))
            out.addAll(model.getQuads(look, side, rand, wrapped, layer));
        if (layer == null || OWN_LAYERS.contains(layer)) addInnerQuads(out, state, side, rand, data);
        cir.setReturnValue(out);
    }

    @Inject(method = "getParticleIcon", at = @At("HEAD"), cancellable = true)
    private void links$particle(ModelData data, CallbackInfoReturnable<TextureAtlasSprite> cir) {
        BlockState look = data.get(CopycatModelProperties.MATERIAL);
        ModelData wrapped = data.get(CopycatModelProperties.WRAPPED_DATA);
        if (wrapped == null) wrapped = data.get(ClientLinks.FRAME);
        if (Frames.framed(look) && wrapped != null) cir.setReturnValue(Minecraft.getInstance().getBlockRenderer().getBlockModel(look).getParticleIcon(wrapped));
    }
}
