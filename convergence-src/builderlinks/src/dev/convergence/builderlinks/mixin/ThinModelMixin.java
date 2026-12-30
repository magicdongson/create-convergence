package dev.convergence.builderlinks.mixin;

import dev.convergence.builderlinks.Thin;
import dev.convergence.builderlinks.ThinQuads;
import dev.convergence.builderlinks.Windows;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.ChunkRenderTypeSet;
import net.neoforged.neoforge.client.model.data.ModelData;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import xfacthd.framedblocks.api.model.data.FramedBlockData;
import xfacthd.framedblocks.client.model.FramedBlockModel;

/** A part with a pane on it draws the pane. */
@Mixin(FramedBlockModel.class)
abstract class ThinModelMixin {
    @Unique private volatile List<ThinQuads.Plane> links$planes;

    @Inject(method = "getModelData", at = @At("RETURN"), cancellable = true)
    private void links$look(BlockAndTintGetter level, BlockPos pos, BlockState state, ModelData data, CallbackInfoReturnable<ModelData> cir) {
        var pane = data.get(Thin.PANE);
        if (pane == null || !Thin.chunky(state)) return;
        var look = ThinQuads.look(level, pos, state, pane);
        if (look != null) cir.setReturnValue(cir.getReturnValue().derive().with(ThinQuads.LOOK, look).build());
    }

    @Inject(method = "getRenderTypes", at = @At("HEAD"), cancellable = true)
    private void links$layers(BlockState state, RandomSource rand, ModelData data, CallbackInfoReturnable<ChunkRenderTypeSet> cir) {
        var look = data.get(ThinQuads.LOOK);
        if (look != null) cir.setReturnValue(ThinQuads.model(look.pane()).getRenderTypes(look.pane(), rand, look.data()));
    }

    @Inject(method = "getQuads(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/core/Direction;Lnet/minecraft/util/RandomSource;Lnet/neoforged/neoforge/client/model/data/ModelData;Lnet/minecraft/client/renderer/RenderType;)Ljava/util/List;", at = @At("HEAD"), cancellable = true)
    private void links$quads(BlockState state, Direction side, RandomSource rand, ModelData data, RenderType layer, CallbackInfoReturnable<List<BakedQuad>> cir) {
        var look = data.get(ThinQuads.LOOK);
        if (look == null || state == null) return;
        if (side != null) { cir.setReturnValue(List.of()); return; }
        List<ThinQuads.Plane> planes = links$planes;
        if (planes == null) {
            var own = data.get(FramedBlockData.PROPERTY);
            ModelData whole = ModelData.builder().with(FramedBlockData.PROPERTY, new FramedBlockData(own.getCamoContent(), false)).build();
            List<BakedQuad> all = new ArrayList<>();
            for (int i = -1; i < 6; i++) all.addAll(((FramedBlockModel) (Object) this).getQuads(state, i < 0 ? null : Direction.from3DDataValue(i), rand, whole, null));
            links$planes = planes = ThinQuads.planes(all);
            Windows.learn(state, planes);
        }
        cir.setReturnValue(ThinQuads.quads(look, state, planes, rand, layer));
    }
}
